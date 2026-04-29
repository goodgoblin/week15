package planner.core.plan;

import org.junit.jupiter.api.Test;
import planner.domain.BlockSource;
import planner.domain.GamePlan;
import planner.domain.Goal;
import planner.domain.Priority;
import planner.domain.SpacingHint;
import planner.domain.Task;
import planner.domain.TimeBlock;
import planner.domain.TimesPerDay;
import planner.domain.WeekRange;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GreedyGamePlannerTest {

    private static final ZoneId ZONE = ZoneId.of("America/Los_Angeles");
    private static final LocalTime WAKE = LocalTime.of(7, 0);
    private static final LocalTime BED  = LocalTime.of(23, 0);

    @Test
    void dogIsWalkedFiveTimesPerDayWithMinNinetyMinuteGap() {
        LocalDate monday = LocalDate.of(2026, 5, 4);
        WeekRange week = new WeekRange(monday, ZONE);

        Goal walkDog = Goal.of("Walk the dog",
                Priority.NORMAL, Duration.ofMinutes(15),
                new TimesPerDay(5, SpacingHint.atLeast(Duration.ofMinutes(90))));

        PlanningInputs inputs = new PlanningInputs(
                week, List.of(walkDog), sleepBlocks(week), List.of(), List.of());

        GamePlan plan = new GreedyGamePlanner(Clock.fixed(week.startInstant(), ZONE)).plan(inputs);

        assertEquals(35, plan.tasks().size(), "expected 5 walks * 7 days");

        Map<LocalDate, List<Task>> byDay = new TreeMap<>();
        for (Task t : plan.tasks()) {
            byDay.computeIfAbsent(t.scheduledStart().atZone(ZONE).toLocalDate(),
                    k -> new ArrayList<>()).add(t);
        }
        assertEquals(7, byDay.size(), "every day in week covered");
        for (var e : byDay.entrySet()) {
            List<Task> day = e.getValue();
            day.sort(Comparator.comparing(Task::scheduledStart));
            assertEquals(5, day.size(), "5 walks on " + e.getKey());

            for (int i = 1; i < day.size(); i++) {
                Duration gap = Duration.between(
                        day.get(i - 1).scheduledEnd(), day.get(i).scheduledStart());
                assertTrue(gap.toMinutes() >= 90,
                        "gap on " + e.getKey() + " between walk " + (i - 1) + " and " + i
                                + " was " + gap);
            }

            LocalTime first = day.get(0).scheduledStart().atZone(ZONE).toLocalTime();
            LocalTime lastEnd = day.get(4).scheduledEnd().atZone(ZONE).toLocalTime();
            assertFalse(first.isBefore(WAKE), "first walk before wake on " + e.getKey());
            assertFalse(lastEnd.isAfter(BED),  "last walk after bed on " + e.getKey());
        }
    }

    /** 23:00 -> 07:00 sleep blocks covering the whole week (no confirmation needed). */
    private static List<TimeBlock> sleepBlocks(WeekRange w) {
        List<TimeBlock> blocks = new ArrayList<>();
        for (int d = 0; d < 7; d++) {
            LocalDate date = w.startDate().plusDays(d);
            blocks.add(new TimeBlock(
                    date.minusDays(1).atTime(BED).atZone(w.zone()).toInstant(),
                    date.atTime(WAKE).atZone(w.zone()).toInstant(),
                    "Sleep", BlockSource.SLEEP));
        }
        LocalDate last = w.startDate().plusDays(6);
        blocks.add(new TimeBlock(
                last.atTime(BED).atZone(w.zone()).toInstant(),
                w.endInstant(),
                "Sleep", BlockSource.SLEEP));
        return blocks;
    }
}

