package gameplay;


import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Scene 1: vehicle selection. Each player picks a vehicle, the number of laps is chosen,
 * the stats of the selected vehicle are shown, and "Start Race" begins the match.
 */
public class SelectionScene {

    /** Called when the player presses Start Race. */
    public interface StartListener {
        void onStart(Vehicle p1, Vehicle p2, int laps);
    }

    private static final String[] TYPES = {"Sports Car", "Truck", "Bike"};

    private final Scene scene;
    private final ComboBox<String> box1 = new ComboBox<>();
    private final ComboBox<String> box2 = new ComboBox<>();
    private final ComboBox<Integer> lapsBox = new ComboBox<>();
    private final Label stats1 = new Label();
    private final Label stats2 = new Label();

    public SelectionScene(StartListener listener) {
        Label title = new Label("Top-Down Racing");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 40));

        box1.getItems().addAll(TYPES);
        box2.getItems().addAll(TYPES);
        box1.setValue("Sports Car");
        box2.setValue("Bike");

        lapsBox.getItems().addAll(1, 3, 5);
        lapsBox.setValue(3);

        stats1.setFont(Font.font("Consolas", 14));
        stats2.setFont(Font.font("Consolas", 14));

        box1.setOnAction(e -> updateStats());
        box2.setOnAction(e -> updateStats());
        updateStats();

        VBox p1 = playerBox("Player 1  (W / A / S / D)", box1, stats1);
        VBox p2 = playerBox("Player 2  (Arrow keys)", box2, stats2);
        HBox players = new HBox(60, p1, p2);
        players.setAlignment(Pos.CENTER);

        HBox lapsRow = new HBox(10, new Label("Number of laps:"), lapsBox);
        lapsRow.setAlignment(Pos.CENTER);

        Button start = new Button("Start Race");
        start.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        start.setOnAction(e -> listener.onStart(
                create(box1.getValue()), create(box2.getValue()), lapsBox.getValue()));

        VBox root = new VBox(25, title, players, lapsRow, start);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));

        scene = new Scene(root, 1000, 750);
    }

    public Scene getScene() { return scene; }

    private VBox playerBox(String heading, ComboBox<String> box, Label stats) {
        Label h = new Label(heading);
        h.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        VBox v = new VBox(10, h, box, stats);
        v.setAlignment(Pos.TOP_CENTER);
        v.setPrefWidth(380);
        return v;
    }

    private void updateStats() {
        stats1.setText(describe(create(box1.getValue())));
        stats2.setText(describe(create(box2.getValue())));
    }

    private String describe(Vehicle v) {
        return String.format("Top speed:    %d%nAcceleration: %d%nHandling:     %d%n%n%s",
                (int) v.getMaxSpeed(), (int) v.getAcceleration(), (int) v.getHandling(),
                v.getSpecialEffect());
    }

    /** Creates a fresh vehicle of the chosen type. */
    private Vehicle create(String type) {
        return switch (type) {
            case "Truck" -> new Truck();
            case "Bike" -> new Bike();
            default -> new SportsCar();
        };
    }
}