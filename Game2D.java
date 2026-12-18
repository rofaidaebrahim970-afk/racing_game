package gameplay;

import javafx.application.Application;
import javafx.stage.Stage;

public class Game2D extends Application {

    private Stage stage;
    private RaceScene currentRace;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Top-Down Racing");
        stage.setResizable(false);
        showMenu();
        stage.show();
    }

    private void showMenu() {
        if (currentRace != null) {
            currentRace.stop();
            currentRace = null;
        }
        SelectionScene menu = new SelectionScene((p1, p2, laps) -> startRace(p1, p2, laps));
        stage.setScene(menu.getScene());
        stage.sizeToScene();
    }

    private void startRace(Vehicle p1, Vehicle p2, int laps) {
        currentRace = new RaceScene(p1, p2, laps, this::showMenu);
        stage.setScene(currentRace.getScene());
        stage.sizeToScene();
        currentRace.start();
    }
}