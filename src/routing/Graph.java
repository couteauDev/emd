package routing;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Graph {

    public record Edge(String to, int weight) {
        public Edge {
            if (weight < 0) {
                throw new IllegalArgumentException("Dijkstra requires non-negative weights");
            }
        }
    }

    private final Map<String, List<Edge>> adjacency = new HashMap<>();

    public void addNode(String id) {
        adjacency.computeIfAbsent(id, k -> new ArrayList<>());
    }

    public void addRoad(String from, String to, int weight) {
        addNode(from);
        addNode(to);
        adjacency.get(from).add(new Edge(to, weight));
        adjacency.get(to).add(new Edge(from, weight)); // roads go both ways
    }

    public List<Edge> neighbors(String id) {
        return adjacency.getOrDefault(id, List.of());
    }

    public boolean hasNode(String id) {
        return adjacency.containsKey(id);
    }

    public Iterable<String> nodes() {
        return adjacency.keySet();
    }
}