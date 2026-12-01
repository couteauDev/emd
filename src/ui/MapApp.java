package ui;

import model.CityMap;
import model.Location;
import routing.Dijkstra;
import routing.Graph;
import routing.RouteResult;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import java.util.HashMap;
import java.util.Map;

public class MapApp extends Application {

    private static final int CELL = 120;       // pixels between grid cells
    private static final int OFFSET = 60;      // margin around the edge
    private static final int NODE_RADIUS = 14;

    private final Graph graph = CityMap.buildGraph();
    private final Map<String, Location> places = new HashMap<>();
    private final Pane mapPane = new Pane();
    private final ComboBox<String> destination = new ComboBox<>();
    private final Label status = new Label();

    @Override
    public void start(Stage stage) {
        for (Location loc : CityMap.locations()) {
            places.put(loc.id(), loc);
            if (!loc.id().equals(CityMap.DISPATCH_CENTER)) {
                destination.getItems().add(loc.id());
            }
        }
        destination.setValue("TPDH");

        Button show = new Button("Show route");
        show.setOnAction(e -> draw());

        HBox controls = new HBox(10, new Label("Dispatch to:"), destination, show, status);
        controls.setPadding(new Insets(10));

        mapPane.setPrefSize(700, 780);
        mapPane.setStyle("-fx-background-color: #1e1e2e;");

        BorderPane root = new BorderPane(mapPane, controls, null, null, null);
        stage.setTitle("APEX Emergency Dispatch, Group 12");
        stage.setScene(new Scene(root));
        draw();
        stage.show();
    }

    private void draw() {
        mapPane.getChildren().clear();

        // Roads: each two-way road is stored twice, so draw it only once.
        for (String from : graph.nodes()) {
            for (Graph.Edge edge : graph.neighbors(from)) {
                if (from.compareTo(edge.to()) < 0) {
                    Location a = places.get(from);
                    Location b = places.get(edge.to());
                    Line road = new Line(x(a), y(a), x(b), y(b));
                    road.setStroke(Color.GRAY);
                    road.setStrokeWidth(2);
                    mapPane.getChildren().add(road);
                }
            }
        }

        // Route: arrows along the shortest path from the dispatch center.
        String target = destination.getValue();
        RouteResult route = new Dijkstra(graph).shortestPath(CityMap.DISPATCH_CENTER, target);
        if (route.reachable()) {
            status.setText("Distance: " + route.distance() + " min");
            for (int i = 0; i < route.path().size() - 1; i++) {
                drawArrow(places.get(route.path().get(i)), places.get(route.path().get(i + 1)));
            }
        } else {
            status.setText("No route to " + target);
        }

        // Nodes on top, so they cover the line ends.
        for (Location loc : places.values()) {
            drawNode(loc, loc.id().equals(target));
        }
    }

    private void drawNode(Location loc, boolean isTarget) {
        boolean isCenter = loc.id().equals(CityMap.DISPATCH_CENTER);
        Color color = isCenter ? Color.LIMEGREEN : (isTarget ? Color.TOMATO : Color.CORNFLOWERBLUE);

        Circle dot = new Circle(x(loc), y(loc), NODE_RADIUS);
        dot.setFill(color);
        dot.setEffect(new DropShadow(10, color));

        Text label = new Text(x(loc) - 45, y(loc) - 22, loc.name());
        label.setFill(Color.WHITE);

        mapPane.getChildren().addAll(dot, label);
    }

    private void drawArrow(Location from, Location to) {
        double x1 = x(from), y1 = y(from), x2 = x(to), y2 = y(to);

        Line line = new Line(x1, y1, x2, y2);
        line.setStroke(Color.ORANGE);
        line.setStrokeWidth(4);
        line.setEffect(new DropShadow(10, Color.ORANGE));

        // Arrowhead at the midpoint, pointing along the road.
        double angle = Math.atan2(y2 - y1, x2 - x1);
        double cos = Math.cos(angle), sin = Math.sin(angle);
        double mx = (x1 + x2) / 2, my = (y1 + y2) / 2;
        double bx = mx - cos * 10, by = my - sin * 10;

        Polygon head = new Polygon(
                mx, my,
                bx - sin * 6, by + cos * 6,
                bx + sin * 6, by - cos * 6);
        head.setFill(Color.ORANGE);
        head.setEffect(new DropShadow(10, Color.ORANGE));

        mapPane.getChildren().addAll(line, head);
    }

    private double x(Location loc) {
        return loc.col() * CELL + OFFSET;
    }

    private double y(Location loc) {
        return loc.row() * CELL + OFFSET;
    }

    public static void main(String[] args) {
        launch(args);
    }
}