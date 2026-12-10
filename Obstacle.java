package game.pkg2d;

/**
 * Cone / rock / barrel. Disappears after being hit (consistent for all obstacles).
 * The speed loss depends on the vehicle, through Vehicle.onCollision().
 */
public class Obstacle extends TrackObject {

    public Obstacle(double x, double y, double size) {
        super(x, y, size, size);
    }

    @Override
    public void applyEffect(Vehicle v) {
        v.onCollision();
        deactivate();
    }
}