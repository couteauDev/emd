package history;

import model.Incident;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DispatchHistory {

    public record Entry(Incident incident, String unitRoute, int distance) {}

    private final Map<String, Entry> byId = new HashMap<>();
    private final List<Entry> ordered = new ArrayList<>();

    public void record(Entry entry) {
        if (byId.containsKey(entry.incident().id())) {
            throw new IllegalStateException("Duplicate incident id: " + entry.incident().id());
        }
        byId.put(entry.incident().id(), entry);
        ordered.add(entry);
    }

    public Entry find(String incidentId) {
        return byId.get(incidentId);
    }

    public List<Entry> all() {
        return List.copyOf(ordered);
    }
}