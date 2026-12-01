package ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class FxCheck extends Application {

    @Override
    public void start(Stage stage) {
        Canvas canvas = new Canvas(300, 200);
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(Color.web("#1e1e2e"));
        g.fillRect(0, 0, 300, 200);
        g.setStroke(Color.CORNFLOWERBLUE);
        g.setLineWidth(3);
        g.strokeLine(40, 100, 260, 100);
        g.setFill(Color.ORANGE);
        g.fillOval(30, 90, 20, 20);
        g.fillOval(250, 90, 20, 20);

        stage.setTitle("JavaFX check");
        stage.setScene(new Scene(new javafx.scene.Group(canvas)));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}