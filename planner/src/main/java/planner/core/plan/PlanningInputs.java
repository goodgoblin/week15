package planner.core.plan;

import planner.domain.CalendarEvent;
import planner.domain.Goal;
import planner.domain.Task;
import planner.domain.TimeBlock;
import planner.domain.WeekRange;

import java.util.List;

public record PlanningInputs(
        WeekRange week,
        List<Goal> goals,
        List<TimeBlock> blocks,
        List<CalendarEvent> events,
        List<Task> existingTasks) {

    public PlanningInputs {
        if (week == null) throw new IllegalArgumentException("week");
        goals = goals == null ? List.of() : List.copyOf(goals);
        blocks = blocks == null ? List.of() : List.copyOf(blocks);
        events = events == null ? List.of() : List.copyOf(events);
        existingTasks = existingTasks == null ? List.of() : List.copyOf(existingTasks);
    }
}

