package routing;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

// Breadth-first search: finds the route with the fewest stops, ignoring road lengths.
public class Bfs {

    private final Graph graph;

    public Bfs(Graph graph) {
        this.graph = graph;
    }

    public RouteResult fewestStops(String start, String target) {
        if (!graph.hasNode(start) || !graph.hasNode(target)) {
            return RouteResult.noRoute();
        }

        Map<String, String> previous = new HashMap<>();
        Set<String> visited = new HashSet<>();
        Queue<String> queue = new ArrayDeque<>();   // FIFO: explores nearest hops first

        visited.add(start);
        queue.add(start);

        while (!queue.isEmpty()) {
            String current = queue.poll();
            if (current.equals(target)) {
                break;
            }
            for (Graph.Edge edge : graph.neighbors(current)) {
                if (visited.add(edge.to())) {   // add returns false if already seen
                    previous.put(edge.to(), current);
                    queue.add(edge.to());
                }
            }
        }

        if (!visited.contains(target)) {
            return RouteResult.noRoute();
        }

        List<String> path = new ArrayList<>();
        for (String at = target; at != null; at = previous.get(at)) {
            path.add(0, at);
            if (at.equals(start)) {
                break;
            }
        }
        // Distance here counts hops, not minutes.
        return new RouteResult(true, path, path.size() - 1);
    }
}