import dispatch.IncidentQueue;
import history.DispatchHistory;
import model.Incident;
import model.Location;
import report.MapRenderer;
import report.ReportGenerator;
import routing.Dijkstra;
import routing.Graph;
import routing.RouteResult;

import java.util.List;
import java.util.Scanner;

public class Main {

    private static final String DISPATCH_CENTER = "CENTER";

    public static void main(String[] args) {
        Graph graph = buildCity();
        List<Location> locations = List.of(
                new Location("CENTER", "Center", 0, 0),
                new Location("HOSP", "Hospital", 0, 4),
                new Location("SCHOOL", "School", 4, 4),
                new Location("MARKET", "Market", 2, 4));

        Dijkstra router = new Dijkstra(graph);
        IncidentQueue queue = new IncidentQueue();
        DispatchHistory history = new DispatchHistory();
        MapRenderer renderer = new MapRenderer();
        ReportGenerator reporter = new ReportGenerator();
        Scanner in = new Scanner(System.in);
        long sequence = 0;

        while (true) {
            System.out.println("""
                    === Emergency Dispatch System ===
                    1. Submit incident
                    2. Dispatch next incident
                    3. Show map
                    4. View history
                    5. Generate report
                    0. Exit""");
            System.out.print("Choose: ");
            String choice = in.nextLine().trim();

            switch (choice) {
                case "1" -> {
                    System.out.print("Incident id: ");
                    String id = in.nextLine().trim();
                    System.out.print("Priority (1-5, 5 = most urgent): ");
                    int priority = Integer.parseInt(in.nextLine().trim());
                    System.out.print("Location id (HOSP, SCHOOL, MARKET): ");
                    String loc = in.nextLine().trim();
                    if (!graph.hasNode(loc)) {
                        System.out.println("Unknown location.");
                        break;
                    }
                    queue.add(new Incident(id, priority, sequence++, loc));
                    System.out.println("Queued. Pending: " + queue.size());
                }
                case "2" -> queue.next().ifPresentOrElse(incident -> {
                    RouteResult r = router.shortestPath(DISPATCH_CENTER, incident.locationId());
                    if (!r.reachable()) {
                        System.out.println("No route to " + incident.locationId());
                        return;
                    }
                    history.record(new DispatchHistory.Entry(
                            incident, String.join(" -> ", r.path()), r.distance()));
                    System.out.println("Dispatched " + incident.id()
                            + " via " + r.path() + " (distance " + r.distance() + ")");
                }, () -> System.out.println("No pending incidents."));
                case "3" -> System.out.print(renderer.render(locations, List.of(), 5, 5));
                case "4" -> history.all().forEach(e ->
                        System.out.println(e.incident().id() + ": " + e.unitRoute()));
                case "5" -> System.out.print(reporter.generate(history));
                case "0" -> {
                    in.close();
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static Graph buildCity() {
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