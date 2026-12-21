package routing;

import java.util.HashSet;
import java.util.Set;

// Recursive depth-first search: answers "can we reach it at all?" without computing a route.
public class Reachability {

    private final Graph graph;

    public Reachability(Graph graph) {
        this.graph = graph;
    }

    public boolean isReachable(String start, String target) {
        if (!graph.hasNode(start) || !graph.hasNode(target)) {
            return false;
        }
        return dfs(start, target, new HashSet<>());
    }

    // Each call goes deeper along one road before trying the next one (the call stack does the work).
    private boolean dfs(String node, String target, Set<String> visited) {
        if (node.equals(target)) {
            return true;
        }
        visited.add(node);
        for (Graph.Edge edge : graph.neighbors(node)) {
            if (!visited.contains(edge.to()) && dfs(edge.to(), target, visited)) {
                return true;
            }
        }
        return false;
    }
}