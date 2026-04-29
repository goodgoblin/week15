package planner.domain;

import java.time.Instant;
import java.util.UUID;

public record Task(
        UUID id,
        UUID goalId,
        Instant scheduledStart,
        Instant scheduledEnd,
        TaskStatus status,
        String sourceTriggerId) {

    public Task {
        if (id == null) throw new IllegalArgumentException("id");
        if (goalId == null) throw new IllegalArgumentException("goalId");
        if (scheduledStart == null || scheduledEnd == null)
            throw new IllegalArgumentException("scheduledStart/scheduledEnd");
        if (scheduledStart.isAfter(scheduledEnd))
            throw new IllegalArgumentException("scheduledStart > scheduledEnd");
        if (status == null) throw new IllegalArgumentException("status");
    }

    public Task withStatus(TaskStatus newStatus) {
        return new Task(id, goalId, scheduledStart, scheduledEnd, newStatus, sourceTriggerId);
    }
}

