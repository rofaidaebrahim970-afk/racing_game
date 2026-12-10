package game.pkg2d;

/**
 * Bonus: oil spill. The vehicle loses steering control for a short time (default 1 second)
 * and keeps sliding in its current direction. Stays on the track.
 */
public class OilSpill extends TrackObject {

    private static final double DEFAULT_DURATION = 1.0;
    private final double duration;

    public OilSpill(double x, double y, double width, double height) {
        this(x, y, width, height, DEFAULT_DURATION);
    }

    public OilSpill(double x, double y, double width, double height, double duration) {
        super(x, y, width, height);
        this.duration = duration;
    }

    @Override
    public void applyEffect(Vehicle v) {
        v.loseControl(duration);
    }
}