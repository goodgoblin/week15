package planner.core.state;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

public record ClassEntry(
        UUID id,
        String title,
        Set<DayOfWeek> days,
        LocalTime startTime,
        LocalTime endTime,
        String calendarId) {

    public ClassEntry {
        if (id == null) throw new IllegalArgumentException("id");
        if (title == null || title.isBlank()) throw new IllegalArgumentException("title");
        if (days == null || days.isEmpty()) throw new IllegalArgumentException("days");
        if (startTime == null || endTime == null) throw new IllegalArgumentException("times");
        if (!startTime.isBefore(endTime)) throw new IllegalArgumentException("startTime must be before endTime");
        if (calendarId == null || calendarId.isBlank()) throw new IllegalArgumentException("calendarId");
        days = EnumSet.copyOf(days);
    }

    public static ClassEntry of(String title, Set<DayOfWeek> days,
                                LocalTime start, LocalTime end) {
        return new ClassEntry(UUID.randomUUID(), title, days, start, end, "Classes");
    }
}

