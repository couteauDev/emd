import org.junit.jupiter.api.Test;
import routing.Dijkstra;
import routing.Graph;
import routing.RouteResult;
import static org.junit.jupiter.api.Assertions.*;

class DijkstraTest {

    @Test
    void findsShortestPath() {
        Graph g = new Graph();
        g.addRoad("A", "B", 4);
        g.addRoad("A", "C", 1);
        g.addRoad("C", "B", 2);

        RouteResult r = new Dijkstra(g).shortestPath("A", "B");

        assertTrue(r.reachable());
        assertEquals(3, r.distance());
        assertEquals(java.util.List.of("A", "C", "B"), r.path());
    }

    @Test
    void unreachableReturnsNoRoute() {
        Graph g = new Graph();
        g.addRoad("A", "B", 1);
        g.addNode("Z");

        assertFalse(new Dijkstra(g).shortestPath("A", "Z").reachable());
    }
}