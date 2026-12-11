package gameplay;


import gameplay.Vehicle;
import gameplay.TrackObject;

/**
 * Speed pad. Gives a temporary boost (default 2 seconds). Stays on the track.
 */
public class Boost extends TrackObject {

    private static final double DEFAULT_DURATION = 2.0;
    private final double duration;

    public Boost(double x, double y, double width, double height) {
        this(x, y, width, height, DEFAULT_DURATION);
    }

    public Boost(double x, double y, double width, double height, double duration) {
        super(x, y, width, height);
        this.duration = duration;
    }

    @Override
    public void applyEffect(Vehicle v) {
        v.applyBoost(duration);
    }
}