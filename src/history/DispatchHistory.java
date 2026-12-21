package history;

import model.Incident;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class DispatchHistory {

    public record Entry(Incident incident, String unitRoute, int distance) {}

    private final Map<String, Entry> byId = new HashMap<>();   // hash table: fast lookup by ID
    private final List<Entry> ordered = new ArrayList<>();     // chronological order for reports
    private final Deque<Entry> undoStack = new ArrayDeque<>(); // stack: last in, first out

    public void record(Entry entry) {
        if (byId.containsKey(entry.incident().id())) {
            throw new IllegalStateException("Duplicate incident id: " + entry.incident().id());
        }
        byId.put(entry.incident().id(), entry);
        ordered.add(entry);
        undoStack.push(entry);
    }

    // Pops the most recent dispatch. The stack and the list stay in sync because both grow at the end.
    public Optional<Entry> undoLast() {
        if (undoStack.isEmpty()) {
            return Optional.empty();
        }
        Entry last = undoStack.pop();
        ordered.remove(ordered.size() - 1);
        byId.remove(last.incident().id());
        return Optional.of(last);
    }

    public Entry find(String incidentId) {
        return byId.get(incidentId);
    }

    public List<Entry> all() {
        return List.copyOf(ordered);
    }
}