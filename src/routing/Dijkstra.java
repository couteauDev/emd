package routing;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

public class Dijkstra {

    private record Entry(String node, int dist) {}

    private final Graph graph;

    public Dijkstra(Graph graph) {
        this.graph = graph;
    }

    public RouteResult shortestPath(String start, String target) {
        if (!graph.hasNode(start) || !graph.hasNode(target)) {
            return RouteResult.noRoute();
        }

        Map<String, Integer> dist = new HashMap<>();
        Map<String, String> previous = new HashMap<>();
        PriorityQueue<Entry> frontier =
                new PriorityQueue<>((a, b) -> Integer.compare(a.dist(), b.dist()));

        dist.put(start, 0);
        frontier.offer(new Entry(start, 0));

        while (!frontier.isEmpty()) {
            Entry current = frontier.poll();

            // Skip stale entries: a shorter way to this node was already found.
            if (current.dist() > dist.getOrDefault(current.node(), Integer.MAX_VALUE)) {
                continue;
            }
            if (current.node().equals(target)) {
                break;
            }

            for (Graph.Edge edge : graph.neighbors(current.node())) {
                int candidate = current.dist() + edge.weight();
                if (candidate < dist.getOrDefault(edge.to(), Integer.MAX_VALUE)) {
                    dist.put(edge.to(), candidate);
                    previous.put(edge.to(), current.node());
                    frontier.offer(new Entry(edge.to(), candidate));
                }
            }
        }

        if (!dist.containsKey(target)) {
            return RouteResult.noRoute();
        }
        return new RouteResult(true, buildPath(previous, start, target), dist.get(target));
    }

    private List<String> buildPath(Map<String, String> previous, String start, String target) {
        List<String> path = new ArrayList<>();
        for (String at = target; at != null; at = previous.get(at)) {
            path.add(0, at);
            if (at.equals(start)) {
                break;
            }
        }
        return path;
    }
}