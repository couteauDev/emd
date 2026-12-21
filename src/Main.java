import dispatch.IncidentQueue;
import history.DispatchHistory;
import history.HistoryStore;
import model.CityMap;
import model.Incident;
import model.Location;
import report.MapRenderer;
import report.ReportGenerator;
import routing.Bfs;
import routing.Dijkstra;
import routing.Graph;
import routing.Reachability;
import routing.RouteResult;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final String DISPATCH_CENTER = CityMap.DISPATCH_CENTER;

    public static void main(String[] args) {
        Graph graph = CityMap.buildGraph();
        List<Location> locations = CityMap.locations();

        Dijkstra router = new Dijkstra(graph);
        Bfs bfs = new Bfs(graph);
        Reachability reachability = new Reachability(graph);
        IncidentQueue queue = new IncidentQueue();
        DispatchHistory history = new DispatchHistory();
        HistoryStore store = new HistoryStore(Path.of("data", "history.csv"));
        MapRenderer renderer = new MapRenderer();
        ReportGenerator reporter = new ReportGenerator();
        Scanner in = new Scanner(System.in);
        long sequence = 0;

        try {
            for (DispatchHistory.Entry saved : store.loadAll()) {
                history.record(saved);
            }
            System.out.println("Loaded " + history.all().size() + " past dispatches.");
        } catch (IOException | RuntimeException ex) {
            System.out.println("Could not load history: " + ex.getMessage());
        }

        while (true) {
            System.out.println("""
                    === APEX Emergency Dispatch System ===
                    1. Submit incident
                    2. Dispatch next incident
                    3. Show map
                    4. View history
                    5. Generate report
                    6. Undo last dispatch
                    7. Fewest stops (BFS)
                    0. Exit""");
            System.out.print("Choose: ");
            String choice = in.nextLine().trim();

            switch (choice) {
                case "1" -> {
                    System.out.print("Incident id: ");
                    String id = in.nextLine().trim();
                    int priority = readInt(in, "Priority (1-5, 5 = most urgent): ", 1, 5);
                    System.out.print("Location id (e.g. TPDH, SCH2, MKT, ISO): ");
                    String loc = in.nextLine().trim().toUpperCase();
                    if (loc.equals(DISPATCH_CENTER) || !graph.hasNode(loc)) {
                        System.out.println("Unknown location. Use an ID from the map, not " + DISPATCH_CENTER + ".");
                        break;
                    }
                    queue.add(new Incident(id, priority, sequence++, loc));
                    System.out.println("Queued. Pending: " + queue.size());
                }
                case "2" -> {
                    var next = queue.next();
                    if (next.isEmpty()) {
                        System.out.println("No pending incidents.");
                        break;
                    }
                    Incident incident = next.get();
                    dispatch(incident, history, store, router, reachability);
                }
                case "3" -> System.out.print(renderer.render(locations, List.of(), 5, 4));
                case "4" -> history.all().forEach(e ->
                        System.out.println(e.incident().id() + ": " + e.unitRoute()));
                case "5" -> System.out.print(reporter.generate(history));
                case "6" -> {
                    var undone = history.undoLast();
                    if (undone.isEmpty()) {
                        System.out.println("Nothing to undo.");
                        break;
                    }
                    try {
                        store.rewrite(history.all());
                        System.out.println("Undid dispatch " + undone.get().incident().id()
                                + ". The incident is not re-queued.");
                    } catch (IOException ex) {
                        System.out.println("Warning: could not update file: " + ex.getMessage());
                    }
                }
                case "7" -> {
                    System.out.print("Destination id: ");
                    String dest = in.nextLine().trim().toUpperCase();
                    RouteResult fewest = bfs.fewestStops(DISPATCH_CENTER, dest);
                    if (!fewest.reachable()) {
                        System.out.println("No route to " + dest);
                    } else {
                        System.out.println("Fewest stops: " + fewest.distance()
                                + " via " + String.join(" -> ", fewest.path()));
                    }
                }
                case "0" -> {
                    in.close();
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void dispatch(Incident incident, DispatchHistory history, HistoryStore store,
                                 Dijkstra router, Reachability reachability) {
        String target = incident.locationId();

        if (history.find(incident.id()) != null) {
            System.out.println("Incident " + incident.id() + " was already dispatched. Skipped.");
            return;
        }
        if (!reachability.isReachable(DISPATCH_CENTER, target)) {
            System.out.println("No route to " + target + " (DFS check)");
            return;
        }
        RouteResult r = router.shortestPath(DISPATCH_CENTER, target);
        if (!r.reachable()) {
            System.out.println("No route to " + target);
            return;
        }
        DispatchHistory.Entry entry = new DispatchHistory.Entry(
                incident, String.join(" -> ", r.path()), r.distance());
        history.record(entry);
        try {
            store.append(entry);
        } catch (IOException ex) {
            System.out.println("Warning: could not save to file: " + ex.getMessage());
        }
        System.out.println("Dispatched " + incident.id()
                + " via " + r.path() + " (distance " + r.distance() + " min)");
    }

    private static int readInt(Scanner in, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String text = in.nextLine().trim();
            try {
                int value = Integer.parseInt(text);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Enter a number from " + min + " to " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("That is not a number. Try again.");
            }
        }
    }
}