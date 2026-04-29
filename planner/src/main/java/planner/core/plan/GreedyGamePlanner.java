package planner.core.plan;

import planner.domain.CalendarEvent;
import planner.domain.DependentOnEvent;
import planner.domain.GamePlan;
import planner.domain.Goal;
import planner.domain.Recurrence;
import planner.domain.SpacingHint;
import planner.domain.Task;
import planner.domain.TaskStatus;
import planner.domain.TimeBlock;
import planner.domain.TimesPerDay;
import planner.domain.TimesPerWeek;
import planner.domain.WeekRange;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Greedy first-fit planner. Pure (no I/O) so it is unit testable. */
public final class GreedyGamePlanner implements GamePlanner {

    private static final Duration STEP = Duration.ofMinutes(15);

    private final Clock clock;

    public GreedyGamePlanner() { this(Clock.systemDefaultZone()); }
    public GreedyGamePlanner(Clock clock) { this.clock = clock; }

    @Override
    public GamePlan plan(PlanningInputs in) {
        List<Interval> free = freeIntervals(in.week(), in.blocks(), in.existingTasks());
        List<Task> placed = new ArrayList<>(in.existingTasks().stream()
                .filter(t -> in.week().contains(t.scheduledStart())).toList());

        // Most-constrained first: dependent-on-event, then by descending priority.
        List<Goal> ordered = in.goals().stream()
                .sorted(Comparator
                        .<Goal, Integer>comparing(g -> g.recurrence() instanceof DependentOnEvent ? 0 : 1)
                        .thenComparing(g -> -g.priority().ordinal()))
                .toList();

        for (Goal g : ordered) {
            Recurrence r = g.recurrence();
            if (r instanceof DependentOnEvent dep) placeDependent(g, dep, in.events(), in.week(), free, placed);
            else if (r instanceof TimesPerDay tpd)  placeTimesPerDay(g, tpd, in.week(), free, placed);
            else if (r instanceof TimesPerWeek tpw) placeTimesPerWeek(g, tpw, in.week(), free, placed);
        }
        placed.sort(Comparator.comparing(Task::scheduledStart));
        return new GamePlan(in.week(), clock.instant(), placed);
    }

    private void placeTimesPerDay(Goal g, TimesPerDay tpd, WeekRange w,
                                  List<Interval> free, List<Task> placed) {
        ZoneId z = w.zone();
        for (int day = 0; day < 7; day++) {
            LocalDate date = w.startDate().plusDays(day);
            Instant from = date.atStartOfDay(z).toInstant();
            Instant to   = date.plusDays(1).atStartOfDay(z).toInstant();
            List<Task> peers = new ArrayList<>();
            for (int i = 0; i < tpd.times(); i++) {
                Optional<Interval> slot = pickSlot(free, from, to,
                        g.estimatedDuration(), tpd.spacing(), peers);
                if (slot.isEmpty()) break;
                Task t = newTask(g, slot.get().start, g.estimatedDuration(), null);
                peers.add(t); placed.add(t); consume(free, t);
            }
        }
    }

    private void placeTimesPerWeek(Goal g, TimesPerWeek tpw, WeekRange w,
                                   List<Interval> free, List<Task> placed) {
        List<Task> peers = new ArrayList<>();
        for (int i = 0; i < tpw.max(); i++) {
            Optional<Interval> slot = pickSlot(free, w.startInstant(), w.endInstant(),
                    g.estimatedDuration(), tpw.spacing(), peers);
            if (slot.isEmpty()) break;
            Task t = newTask(g, slot.get().start, g.estimatedDuration(), null);
            peers.add(t); placed.add(t); consume(free, t);
        }
    }

    private void placeDependent(Goal g, DependentOnEvent dep, List<CalendarEvent> events,
                                WeekRange w, List<Interval> free, List<Task> placed) {
        for (CalendarEvent ev : events) {
            if (!matches(dep.matcher(), ev)) continue;
            Instant winStart, winEnd;
            switch (dep.anchor()) {
                case AFTER_EVENT  -> { winStart = ev.end();   winEnd = ev.end().plus(dep.window()); }
                case BEFORE_EVENT -> { winStart = ev.start().minus(dep.window()); winEnd = ev.start(); }
                default           -> { winStart = ev.start().minus(dep.window()); winEnd = ev.end().plus(dep.window()); }
            }
            if (winStart.isBefore(w.startInstant())) winStart = w.startInstant();
            if (winEnd.isAfter(w.endInstant()))      winEnd   = w.endInstant();
            if (!winStart.isBefore(winEnd)) continue;

            Optional<Interval> slot = pickSlot(free, winStart, winEnd,
                    g.estimatedDuration(), dep.spacing(), List.of());
            if (slot.isPresent()) {
                Task t = newTask(g, slot.get().start, g.estimatedDuration(), ev.id());
                placed.add(t); consume(free, t);
            }
        }
    }

    private static Optional<Interval> pickSlot(List<Interval> free, Instant from, Instant to,
                                               Duration duration, SpacingHint spacing, List<Task> peers) {
        for (Interval iv : free) {
            Instant s = iv.start.isBefore(from) ? from : iv.start;
            Instant e = iv.end.isAfter(to) ? to : iv.end;
            if (!s.isBefore(e)) continue;
            if (Duration.between(s, e).compareTo(duration) < 0) continue;
            for (Instant c = s; !c.plus(duration).isAfter(e); c = c.plus(STEP)) {
                if (respectsSpacing(c, duration, spacing, peers))
                    return Optional.of(new Interval(c, c.plus(duration)));
            }
        }
        return Optional.empty();
    }

    private static boolean respectsSpacing(Instant start, Duration dur, SpacingHint hint, List<Task> peers) {
        if (hint == null || hint.minGap().isZero()) return true;
        Instant end = start.plus(dur);
        for (Task p : peers) {
            if (start.isBefore(p.scheduledEnd()) && end.isAfter(p.scheduledStart())) return false;
            Duration gap = end.isBefore(p.scheduledStart())
                    ? Duration.between(end, p.scheduledStart())
                    : Duration.between(p.scheduledEnd(), start);
            if (gap.compareTo(hint.minGap()) < 0) return false;
        }
        return true;
    }

    private static boolean matches(String matcher, CalendarEvent ev) {
        if (matcher.startsWith("calendar:"))
            return matcher.substring("calendar:".length()).equals(ev.calendarId());
        return ev.title() != null && ev.title().matches(matcher);
    }

    private static List<Interval> freeIntervals(WeekRange w, List<TimeBlock> blocks, List<Task> existing) {
        List<Interval> out = new ArrayList<>(List.of(new Interval(w.startInstant(), w.endInstant())));
        for (TimeBlock b : blocks)  out = subtract(out, b.start(), b.end());
        for (Task t : existing)     out = subtract(out, t.scheduledStart(), t.scheduledEnd());
        return out;
    }

    private static List<Interval> subtract(List<Interval> ivs, Instant s, Instant e) {
        List<Interval> out = new ArrayList<>();
        for (Interval iv : ivs) {
            if (!iv.end.isAfter(s) || !iv.start.isBefore(e)) { out.add(iv); continue; }
            if (iv.start.isBefore(s)) out.add(new Interval(iv.start, s));
            if (iv.end.isAfter(e))    out.add(new Interval(e, iv.end));
        }
        return out;
    }

    private static void consume(List<Interval> free, Task t) {
        List<Interval> updated = subtract(free, t.scheduledStart(), t.scheduledEnd());
        free.clear(); free.addAll(updated);
    }

    private static Task newTask(Goal g, Instant start, Duration dur, String triggerId) {
        return new Task(UUID.randomUUID(), g.id(), start, start.plus(dur),
                TaskStatus.PENDING, triggerId);
    }

    private record Interval(Instant start, Instant end) {}
}

