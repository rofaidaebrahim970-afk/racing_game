package gameplay;

import java.util.ArrayList;
import java.util.List;

/**
 * The race track (rectangular ring). Pure game logic: no JavaFX.
 * Stores checkpoints, the finish line, track objects and start positions,
 * so nothing about the layout is hard-coded inside the vehicle classes.
 *
 * Road = the area between the outer rectangle and the inner rectangle.
 * Everything else is grass (slows the vehicle down).
 */
public class Track {

    // ---- Scene size ----
    private final double width = 1000;
    private final double height = 700;

    // ---- Outer and inner rectangles (the road is the ring between them) ----
    private final Rect outer = new Rect(50, 50, 900, 600);   // x: 50..950,  y: 50..650
    private final Rect inner = new Rect(230, 190, 540, 320); // x: 230..770, y: 190..510

    // ---- Finish line (bottom straight, crossing the whole road width) ----
    private final Rect finishLine = new Rect(495, 510, 10, 140);

    private final List<Rect> checkpoints = new ArrayList<>();
    private final List<TrackObject> objects = new ArrayList<>();

    // start positions (center of the vehicle), behind the finish line
    private final double[][] startPositions = {
        {430, 550},  // player 1
        {430, 610}   // player 2
    };
    private final double startHeading = 0; // facing right

    public Track() {
        buildCheckpoints();
        buildObjects();
    }

    // ================= Layout =================

    /** Checkpoints are invisible rectangles placed around the ring in driving order. */
    private void buildCheckpoints() {
        checkpoints.add(new Rect(770, 345, 180, 20));  // 0: right side
        checkpoints.add(new Rect(600, 50, 20, 140));   // 1: top right
        checkpoints.add(new Rect(380, 50, 20, 140));   // 2: top left
        checkpoints.add(new Rect(50, 345, 180, 20));   // 3: left side
        checkpoints.add(new Rect(300, 510, 20, 140));  // 4: bottom left (just before the finish)
    }

    /** Obstacles, boosts and oil spills at fixed positions (all on the road). */
    private void buildObjects() {
        // Obstacles
        objects.add(new Obstacle(840, 450, 30));
        objects.add(new Obstacle(700, 100, 30));
        objects.add(new Obstacle(100, 250, 30));
        objects.add(new Obstacle(340, 580, 30));

        // Boosts
        objects.add(new Boost(850, 250, 50, 30));
        objects.add(new Boost(480, 100, 50, 30));
        objects.add(new Boost(120, 430, 50, 30));

        // Oil spills
        objects.add(new OilSpill(620, 560, 60, 40));
        objects.add(new OilSpill(90, 300, 60, 40));
    }

    // ================= Road / walls =================

    /** True if the point is on the asphalt (inside outer, but not inside inner). */
    public boolean isOnRoad(double px, double py) {
        return outer.contains(px, py) && !inner.contains(px, py);
    }

    /** True if the point is still inside the screen (hard wall). */
    public boolean isInsideScreen(double px, double py) {
        return px >= 0 && px <= width && py >= 0 && py <= height;
    }

    // ================= Lap / checkpoint logic =================

    /**
     * Updates the vehicle's progress. Call once per frame for each vehicle.
     * - The vehicle must cross the checkpoints in order.
     * - The finish line only counts after ALL checkpoints were passed.
     *   Driving back and forth over the line does not increase the lap count.
     *
     * @return true if a lap was just completed
     */
    public boolean updateProgress(Vehicle v) {
        double px = v.getX();
        double py = v.getY();
        int index = v.getCurrentCheckpoint();

        if (index < checkpoints.size()) {
            if (checkpoints.get(index).contains(px, py)) {
                v.advanceCheckpoint();
            }
            return false;
        }

        // all checkpoints passed: now the finish line counts
        if (finishLine.contains(px, py)) {
            v.incrementLap();
            v.resetCheckpointProgress();
            return true;
        }
        return false;
    }

    // ================= Getters =================

    public double getWidth() { return width; }
    public double getHeight() { return height; }

    public Rect getOuter() { return outer; }
    public Rect getInner() { return inner; }
    public Rect getFinishLine() { return finishLine; }
    public List<Rect> getCheckpoints() { return checkpoints; }
    public List<TrackObject> getObjects() { return objects; }
    public double getStartHeading() { return startHeading; }

    public double getStartX(int playerIndex) { return startPositions[playerIndex][0]; }
    public double getStartY(int playerIndex) { return startPositions[playerIndex][1]; }

    /** Puts obstacles back (used on Restart). */
    public void reset() {
        for (TrackObject o : objects) o.reset();
    }

    // ================= Simple rectangle (no JavaFX) =================

    public static class Rect {
        private final double x, y, w, h;

        public Rect(double x, double y, double w, double h) {
            this.x = x; this.y = y; this.w = w; this.h = h;
        }

        public boolean contains(double px, double py) {
            return px >= x && px <= x + w && py >= y && py <= y + h;
        }

        public double getX() { return x; }
        public double getY() { return y; }
        public double getWidth() { return w; }
        public double getHeight() { return h; }
    }
}