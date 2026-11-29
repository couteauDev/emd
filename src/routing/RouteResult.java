package routing;

import java.util.List;

public record RouteResult(boolean reachable, List<String> path, int distance) {

    public static RouteResult noRoute() {
        return new RouteResult(false, List.of(), -1);
    }
}