package planner.domain;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

public record Goal(
        UUID id,
        String name,
        Priority priority,
        Duration estimatedDuration,
        Recurrence recurrence,
        List<UUID> dependsOn) {

    public Goal {
        if (id == null) throw new IllegalArgumentException("id");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name");
        if (priority == null) throw new IllegalArgumentException("priority");
        if (estimatedDuration == null
                || estimatedDuration.isNegative()
                || estimatedDuration.isZero())
            throw new IllegalArgumentException("estimatedDuration must be > 0");
        if (recurrence == null) throw new IllegalArgumentException("recurrence");
        dependsOn = dependsOn == null ? List.of() : List.copyOf(dependsOn);
    }

    public static Goal of(String name, Priority priority,
                          Duration estimatedDuration, Recurrence recurrence) {
        return new Goal(UUID.randomUUID(), name, priority,
                estimatedDuration, recurrence, List.of());
    }
}

