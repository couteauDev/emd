package model;

import routing.Graph;
import java.util.List;

public final class CityMap {

    private CityMap() {}

    // Grid positions (row, col) control where each place is drawn on the map.
    public static List<Location> locations() {
        return List.of(
                new Location("CENTER", "Center", 2, 0),
                new Location("A", "Junction A", 2, 2),
                new Location("HOSP", "Hospital", 0, 4),
                new Location("MARKET", "Market", 2, 4),
                new Location("SCHOOL", "School", 4, 4),
                new Location("ISOLATED", "Isolated", 4, 0));
    }

    public static Graph buildGraph() {
        Graph g = new Graph();
        g.addRoad("CENTER", "A", 2);
        g.addRoad("A", "HOSP", 4);
        g.addRoad("A", "MARKET", 3);
        g.addRoad("MARKET", "SCHOOL", 2);
        g.addRoad("HOSP", "SCHOOL", 6);
        g.addNode("ISOLATED");
        return g;
    }
}