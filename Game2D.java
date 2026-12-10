package game.pkg2d;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class Game2D extends Application {

    @Override
    public void start(Stage stage) {
        StackPane root = new StackPane(new Label("JavaFX works!"));
        stage.setScene(new Scene(root, 400, 300));
        stage.setTitle("Test");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}