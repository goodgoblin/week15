package planner.core.state;

import planner.domain.Goal;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** In-memory store of {@link Goal}s with change listeners. */
public final class GoalManager {

    public interface Listener { void onChanged(); }

    private final List<Goal> goals = new ArrayList<>();
    private final List<Listener> listeners = new ArrayList<>();

    public List<Goal> all() { return List.copyOf(goals); }

    public void add(Goal goal) {
        goals.add(goal);
        fire();
    }

    public void update(Goal goal) {
        for (int i = 0; i < goals.size(); i++) {
            if (goals.get(i).id().equals(goal.id())) {
                goals.set(i, goal);
                fire();
                return;
            }
        }
        throw new IllegalArgumentException("unknown goal: " + goal.id());
    }

    public void remove(UUID id) {
        if (goals.removeIf(g -> g.id().equals(id))) fire();
    }

    public void addListener(Listener l) { listeners.add(l); }

    private void fire() { for (Listener l : listeners) l.onChanged(); }
}

