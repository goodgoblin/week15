package planner.domain;

import java.time.Instant;
import java.util.List;

public record GamePlan(WeekRange week, Instant generatedAt, List<Task> tasks) {
    public GamePlan {
        if (week == null) throw new IllegalArgumentException("week");
        if (generatedAt == null) throw new IllegalArgumentException("generatedAt");
        tasks = tasks == null ? List.of() : List.copyOf(tasks);
    }
}

