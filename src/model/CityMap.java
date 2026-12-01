package model;

import routing.Graph;
import java.util.List;

public final class CityMap {

    private CityMap() {}

    // Dispatch center: every route starts here.
    public static final String DISPATCH_CENTER = "PUP";

    // Grid positions (row, col) control where each place is drawn on the map.
    public static List<Location> locations() {
        return List.of(
                new Location("PUP", "PUP Taguig (Dispatch Center)", 2, 1),
                new Location("TCH", "Taguig City Hall", 0, 0),
                new Location("TPDH", "Taguig-Pateros District Hospital", 0, 1),
                new Location("FIRE", "Fire Station", 0, 2),
                new Location("POLICE", "Police Station", 0, 3),
                new Location("MKT", "Public Market", 1, 0),
                new Location("SCH2", "Elementary School", 1, 1),
                new Location("CLINIC", "Health Center", 1, 2),
                new Location("MALL", "Shopping Mall", 1, 3),
                new Location("PARK", "Public Park", 2, 0),
                new Location("BRIDGE", "Bridge Junction", 2, 2),
                new Location("STAD", "Sports Complex", 2, 3),
                new Location("CHURCH", "Church", 3, 0),
                new Location("COMM", "Commercial Area", 3, 1),
                new Location("HALL", "Barangay Hall", 3, 2),
                new Location("TERM", "Jeepney Terminal", 3, 3),
                new Location("SUB", "Subdivision", 4, 0),
                new Location("RES", "Residential Area", 4, 1),
                new Location("WATER", "Water Pumping Station", 4, 2),
                new Location("ISO", "Isolated Area", 4, 3));
    }

    // Roads are two-way. Weights are illustrative travel times in minutes.
    public static Graph buildGraph() {
        Graph g = new Graph();

        // Row 0
        g.addRoad("TCH", "TPDH", 4);
        g.addRoad("TPDH", "FIRE", 3);
        g.addRoad("FIRE", "POLICE", 3);

        // Row 1
        g.addRoad("MKT", "SCH2", 3);
        g.addRoad("SCH2", "CLINIC", 2);
        g.addRoad("CLINIC", "MALL", 4);

        // Row 2
        g.addRoad("PUP", "BRIDGE", 3);
        g.addRoad("BRIDGE", "STAD", 4);
        g.addRoad("PUP", "SCH2", 2);
        g.addRoad("BRIDGE", "CLINIC", 3);
        g.addRoad("STAD", "MALL", 2);
        g.addRoad("PARK", "PUP", 5);

        // Row 3
        g.addRoad("CHURCH", "COMM", 3);
        g.addRoad("COMM", "HALL", 4);
        g.addRoad("HALL", "TERM", 3);

        // Row 4
        g.addRoad("SUB", "RES", 3);
        g.addRoad("RES", "WATER", 4);

        // Vertical links between rows
        g.addRoad("TCH", "MKT", 2);
        g.addRoad("TPDH", "SCH2", 3);
        g.addRoad("FIRE", "CLINIC", 4);
        g.addRoad("POLICE", "MALL", 3);
        g.addRoad("MKT", "PARK", 2);
        g.addRoad("PARK", "CHURCH", 3);
        g.addRoad("BRIDGE", "HALL", 3);
        g.addRoad("STAD", "TERM", 2);
        g.addRoad("CHURCH", "SUB", 2);
        g.addRoad("COMM", "RES", 3);
        g.addRoad("HALL", "WATER", 3);

        // ISO has no roads, so it is unreachable. This demonstrates the "No route" case.
        g.addNode("ISO");

        return g;
    }
}