package planner.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

public record WeekRange(LocalDate startDate, ZoneId zone) {
    public WeekRange {
        if (startDate == null) throw new IllegalArgumentException("startDate");
        if (zone == null) throw new IllegalArgumentException("zone");
    }

    public Instant startInstant() {
        return startDate.atStartOfDay(zone).toInstant();
    }

    public Instant endInstant() {
        return startDate.plusDays(7).atStartOfDay(zone).toInstant();
    }

    public boolean contains(Instant t) {
        return !t.isBefore(startInstant()) && t.isBefore(endInstant());
    }
}

