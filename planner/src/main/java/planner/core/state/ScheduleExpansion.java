package planner.core.state;

import planner.domain.BlockSource;
import planner.domain.CalendarEvent;
import planner.domain.TimeBlock;
import planner.domain.WeekRange;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

/** Expands recurring class entries into concrete weekly {@link TimeBlock}s and {@link CalendarEvent}s. */
public final class ScheduleExpansion {

    private ScheduleExpansion() {}

    public record Expanded(List<TimeBlock> blocks, List<CalendarEvent> events) {}

    public static Expanded expand(List<ClassEntry> entries, WeekRange week) {
        List<TimeBlock> blocks = new ArrayList<>();
        List<CalendarEvent> events = new ArrayList<>();
        for (ClassEntry e : entries) {
            for (int day = 0; day < 7; day++) {
                LocalDate date = week.startDate().plusDays(day);
                if (!e.days().contains(date.getDayOfWeek())) continue;
                Instant start = ZonedDateTime.of(date, e.startTime(), week.zone()).toInstant();
                Instant end   = ZonedDateTime.of(date, e.endTime(),   week.zone()).toInstant();
                blocks.add(new TimeBlock(start, end, e.title(), BlockSource.LOCAL));
                String evId = e.id() + "@" + date;
                events.add(new CalendarEvent(evId, e.title(), start, end, e.calendarId()));
            }
        }
        return new Expanded(blocks, events);
    }

    public static List<TimeBlock> sleepBlocks(WeekRange week) {
        List<TimeBlock> out = new ArrayList<>();
        for (int day = 0; day < 7; day++) {
            LocalDate date = week.startDate().plusDays(day);
            Instant nightStart = ZonedDateTime.of(date, java.time.LocalTime.of(23, 0), week.zone()).toInstant();
            Instant nightEnd   = ZonedDateTime.of(date.plusDays(1), java.time.LocalTime.of(7, 0), week.zone()).toInstant();
            out.add(new TimeBlock(nightStart, nightEnd, "Sleep", BlockSource.SLEEP));
        }
        Instant weekStart = week.startInstant();
        Instant firstMorning = ZonedDateTime.of(week.startDate(), java.time.LocalTime.of(7, 0), week.zone()).toInstant();
        if (weekStart.isBefore(firstMorning))
            out.add(0, new TimeBlock(weekStart, firstMorning, "Sleep", BlockSource.SLEEP));
        return out;
    }
}

