package planner.domain;

import java.time.Instant;

public record CalendarEvent(
        String id, String title, Instant start, Instant end, String calendarId) {
    public CalendarEvent {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("id");
        if (start == null || end == null) throw new IllegalArgumentException("start/end");
        if (start.isAfter(end)) throw new IllegalArgumentException("start > end");
    }
}

