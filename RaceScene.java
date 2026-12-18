package gameplay;

import java.util.HashSet;
import java.util.Set;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Race screen: draws the track and vehicles, runs the game loop, handles two players,
 * shows HUD + countdown + winner. All game rules stay in Vehicle / Track / TrackObject.
 */
public class RaceScene {

    private static final double VEHICLE_W = 40;
    private static final double VEHICLE_H = 20;
    private static final int TOTAL_LAPS = 3;
    private static final double LEGEND_H = 50;

    private final Track track = new Track();
    private final Vehicle[] vehicles;
    private final Color[] colors = {Color.CRIMSON, Color.DODGERBLUE};

    private final Set<KeyCode> keys = new HashSet<>();

    private final Pane root = new Pane();
    private final Scene scene;

    private final Rectangle[] vehicleShapes = new Rectangle[2];
    private final Rectangle[] objectShapes;
    private final Label[] hud = new Label[2];
    private final Label timerLabel = new Label();
    private final Label centerLabel = new Label();

    // last position of each vehicle that was on the road
    private final double[][] lastGood = new double[2][2];

    private AnimationTimer timer;
    private long lastNanos;
    private double countdown = 3.0;     // 3-2-1-GO
    private boolean racing = false;
    private boolean raceOver = false;
    private double raceTime = 0;

    public RaceScene(Vehicle p1, Vehicle p2) {
        this.vehicles = new Vehicle[]{p1, p2};
        this.objectShapes = new Rectangle[track.getObjects().size()];

        buildTrack();
        buildObjects();
        buildVehicles();
        buildHud();
        buildLegend();

        scene = new Scene(root, track.getWidth(), track.getHeight() + LEGEND_H);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            keys.add(e.getCode());
            e.consume();
        });
        scene.addEventFilter(KeyEvent.KEY_RELEASED, e -> {
            keys.remove(e.getCode());
            e.consume();
        });
        root.setFocusTraversable(true);
        scene.setOnMouseClicked(e -> root.requestFocus());

        resetRace();
    }

    public Scene getScene() { return scene; }

    // ================= Building the visuals =================

    private void buildTrack() {
        root.setStyle("-fx-background-color: #2e7d32;"); // grass

        Track.Rect o = track.getOuter();
        Rectangle road = new Rectangle(o.getX(), o.getY(), o.getWidth(), o.getHeight());
        road.setFill(Color.DIMGRAY);

        Track.Rect i = track.getInner();
        Rectangle island = new Rectangle(i.getX(), i.getY(), i.getWidth(), i.getHeight());
        island.setFill(Color.web("#2e7d32"));

        Track.Rect f = track.getFinishLine();
        Rectangle finish = new Rectangle(f.getX(), f.getY(), f.getWidth(), f.getHeight());
        finish.setFill(Color.WHITE);

        root.getChildren().addAll(road, island, finish);
    }

    private void buildObjects() {
        int n = 0;
        for (TrackObject obj : track.getObjects()) {
            Rectangle r = new Rectangle(obj.getX(), obj.getY(), obj.getWidth(), obj.getHeight());
            if (obj instanceof Obstacle) r.setFill(Color.ORANGE);       // drawing only
            else if (obj instanceof Boost) r.setFill(Color.LIMEGREEN);
            else r.setFill(Color.BLACK);                                // oil spill
            objectShapes[n++] = r;
            root.getChildren().add(r);
        }
    }

    private void buildVehicles() {
        for (int i = 0; i < 2; i++) {
            Rectangle r = new Rectangle(VEHICLE_W, VEHICLE_H, colors[i]);
            r.setStroke(Color.WHITE);
            vehicleShapes[i] = r;
            root.getChildren().add(r);
        }
    }

    private void buildHud() {
        Font f = Font.font("Consolas", FontWeight.BOLD, 14);
        for (int i = 0; i < 2; i++) {
            hud[i] = new Label();
            hud[i].setFont(f);
            hud[i].setTextFill(Color.WHITE);
            hud[i].setLayoutX(i == 0 ? 15 : 800);
            hud[i].setLayoutY(10);
            root.getChildren().add(hud[i]);
        }
        timerLabel.setFont(f);
        timerLabel.setTextFill(Color.YELLOW);
        timerLabel.setLayoutX(460);
        timerLabel.setLayoutY(10);

        centerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 72));
        centerLabel.setTextFill(Color.WHITE);
        centerLabel.setLayoutX(380);
        centerLabel.setLayoutY(280);

        root.getChildren().addAll(timerLabel, centerLabel);
    }

    /** Color guide under the track: explains what every color / shape means. */
    private void buildLegend() {
        double y = track.getHeight() + 8;
        Rectangle bar = new Rectangle(0, track.getHeight(), track.getWidth(), LEGEND_H);
        bar.setFill(Color.web("#212121"));
        root.getChildren().add(bar);

        String[] names = {"Road (drive here)", "Grass (not allowed)", "Obstacle", "Boost", "Oil spill",
                          "Finish line", "Player 1", "Player 2"};
        Color[] cols = {Color.DIMGRAY, Color.web("#2e7d32"), Color.ORANGE, Color.LIMEGREEN, Color.BLACK,
                        Color.WHITE, Color.CRIMSON, Color.DODGERBLUE};
        double x = 12;
        for (int i = 0; i < names.length; i++) {
            Rectangle sw = new Rectangle(x, y + 2, 16, 16);
            sw.setFill(cols[i]);
            sw.setStroke(Color.WHITE);
            Label l = new Label(names[i]);
            l.setTextFill(Color.WHITE);
            l.setFont(Font.font("Arial", 12));
            l.setLayoutX(x + 22);
            l.setLayoutY(y + 1);
            root.getChildren().addAll(sw, l);
            x += 22 + names[i].length() * 6.6 + 14;
        }
        Label tip = new Label("P1: W/A/S/D     P2: Arrow keys     Steering works only while moving. "
                + "Orange = slows you, Green = speed boost, Black = lose control for 1 second.");
        tip.setTextFill(Color.LIGHTGRAY);
        tip.setFont(Font.font("Arial", 12));
        tip.setLayoutX(12);
        tip.setLayoutY(y + 22);
        root.getChildren().add(tip);
    }

    // ================= Race control =================

    private void resetRace() {
        track.reset();
        for (int i = 0; i < 2; i++) {
            vehicles[i].reset(track.getStartX(i), track.getStartY(i), track.getStartHeading());
            lastGood[i][0] = track.getStartX(i);
            lastGood[i][1] = track.getStartY(i);
        }
        countdown = 3.0;
        racing = false;
        raceOver = false;
        raceTime = 0;
        keys.clear();
        refresh();
    }

    public void start() {
        Platform.runLater(() -> root.requestFocus());
        lastNanos = 0;
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastNanos == 0) { lastNanos = now; return; }
                double dt = Math.min((now - lastNanos) / 1_000_000_000.0, 0.05);
                lastNanos = now;
                update(dt);
                refresh();
            }
        };
        timer.start();
    }

    public void stop() {
        if (timer != null) timer.stop();
    }

    // ================= Game loop =================

    private void update(double dt) {
        if (raceOver) return;

        // countdown: nobody can move
        if (!racing) {
            countdown -= dt;
            if (countdown <= 0) {
                racing = true;
                centerLabel.setText("GO!");
            } else {
                centerLabel.setText(String.valueOf((int) Math.ceil(countdown)));
            }
            return;
        }
        if (countdown > -0.8) {          // show GO! briefly
            countdown -= dt;
            centerLabel.setText(countdown > -0.8 ? "GO!" : "");
        }

        raceTime += dt;

        for (int i = 0; i < 2; i++) {
            Vehicle v = vehicles[i];
            if (v.isFinished()) continue;

            boolean up, down, left, right;
            if (i == 0) {
                up = keys.contains(KeyCode.W);  down = keys.contains(KeyCode.S);
                left = keys.contains(KeyCode.A); right = keys.contains(KeyCode.D);
            } else {
                up = keys.contains(KeyCode.UP);  down = keys.contains(KeyCode.DOWN);
                left = keys.contains(KeyCode.LEFT); right = keys.contains(KeyCode.RIGHT);
            }
            int steer = (right ? 1 : 0) - (left ? 1 : 0);

            v.update(dt, up, down, steer);

            // walls: the vehicle must stay on the gray road
            if (!track.isOnRoad(v.getX(), v.getY())) {
                v.stopAndSetPosition(lastGood[i][0], lastGood[i][1]);
            } else {
                lastGood[i][0] = v.getX();
                lastGood[i][1] = v.getY();
            }

            // polymorphism: same call for every object type
            double bx = v.getX() - VEHICLE_W / 2, by = v.getY() - VEHICLE_H / 2;
            for (TrackObject obj : track.getObjects()) {
                if (obj.isActive() && obj.intersects(bx, by, VEHICLE_W, VEHICLE_H)) {
                    obj.applyEffect(v);
                }
            }

            // checkpoints + laps
            if (track.updateProgress(v) && v.getLapCount() >= TOTAL_LAPS) {
                v.finishRace(raceTime);
                finishRace(i);
                return;
            }
        }
    }

    private void finishRace(int winner) {
        raceOver = true;
        showWinner(winner);
    }

    // ================= Drawing =================

    private void refresh() {
        for (int i = 0; i < 2; i++) {
            Vehicle v = vehicles[i];
            Rectangle r = vehicleShapes[i];
            r.setX(v.getX() - VEHICLE_W / 2);
            r.setY(v.getY() - VEHICLE_H / 2);
            r.setRotate(v.getHeading());   // visual rotation = heading

            hud[i].setText(String.format("P%d  %s%nLap %d/%d%nSpeed %d",
                    i + 1, v.getName(),
                    Math.min(v.getLapCount() + 1, TOTAL_LAPS), TOTAL_LAPS,
                    (int) Math.abs(v.getSpeed())));
        }
        int k = 0;
        for (TrackObject obj : track.getObjects()) {
            objectShapes[k++].setVisible(obj.isActive());
        }
        timerLabel.setText(String.format("Time %.1f s", raceTime));
    }

    // ================= Winner popup =================

    private void showWinner(int winner) {
        Label title = new Label("Player " + (winner + 1) + " wins!  (" + vehicles[winner].getName() + ")");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        title.setTextFill(Color.WHITE);

        Label time = new Label(String.format("Time: %.2f s", vehicles[winner].getFinishTime()));
        time.setFont(Font.font("Arial", 22));
        time.setTextFill(Color.WHITE);

        Button restart = new Button("Restart");
        Button menu = new Button("Back to Menu");

        HBox buttons = new HBox(15, restart, menu);
        buttons.setAlignment(Pos.CENTER);
        VBox box = new VBox(15, title, time, buttons);
        box.setAlignment(Pos.CENTER);
        box.setStyle("-fx-background-color: rgba(0,0,0,0.75); -fx-padding: 30;");

        StackPane overlay = new StackPane(box);
        overlay.setPrefSize(track.getWidth(), track.getHeight());

        restart.setOnAction(e -> {
            root.getChildren().remove(overlay);
            resetRace();
            root.requestFocus();
        });
        menu.setOnAction(e -> {
            // for now: also restarts. Later this will switch to the selection scene.
            root.getChildren().remove(overlay);
            resetRace();
            root.requestFocus();
        });

        root.getChildren().add(overlay);
    }
}