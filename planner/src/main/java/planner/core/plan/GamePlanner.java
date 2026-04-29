package planner.core.plan;

import planner.domain.GamePlan;

public interface GamePlanner {
    GamePlan plan(PlanningInputs inputs);
}

