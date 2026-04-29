package planner.core.state;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** In-memory store of recurring class {@link ClassEntry}s with change listeners. */
public final class ScheduleManager {

    public interface Listener { void onChanged(); }

    private final List<ClassEntry> entries = new ArrayList<>();
    private final List<Listener> listeners = new ArrayList<>();

    public List<ClassEntry> all() { return List.copyOf(entries); }

    public void add(ClassEntry entry) {
        entries.add(entry);
        fire();
    }

    public void update(ClassEntry entry) {
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).id().equals(entry.id())) {
                entries.set(i, entry);
                fire();
                return;
            }
        }
        throw new IllegalArgumentException("unknown class entry: " + entry.id());
    }

    public void remove(UUID id) {
        if (entries.removeIf(e -> e.id().equals(id))) fire();
    }

    public void addListener(Listener l) { listeners.add(l); }

    private void fire() { for (Listener l : listeners) l.onChanged(); }
}

