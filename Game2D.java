package gameplay;

import javafx.application.Application;
import javafx.stage.Stage;

public class Game2D extends Application {

    @Override
    public void start(Stage stage) {
        RaceScene race = new RaceScene(new SportsCar(), new Bike());
        stage.setScene(race.getScene());
        stage.setTitle("Top-Down Racing");
        stage.setResizable(false);
        stage.show();
        stage.requestFocus();
        stage.toFront();
        race.start();
    }
}