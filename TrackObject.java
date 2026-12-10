package game.pkg2d;

/**
 * Base class for everything placed on the track (obstacles, boosts, oil spills).
 * Pure game logic: no JavaFX. The UI reads x, y, width, height to draw it.
 *
 * The game loop only does:
 *     if (obj.isActive() && obj.intersects(vx, vy, vw, vh)) obj.applyEffect(vehicle);
 * and never checks the exact type (polymorphism).
 */
public abstract class TrackObject {

    private final double x;
    private final double y;
    private final double width;
    private final double height;
    private boolean active = true;

    protected TrackObject(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    /** What happens to the vehicle when it touches this object. */
    public abstract void applyEffect(Vehicle v);

    /** Simple rectangle overlap test (vehicle box given by its top-left corner and size). */
    public boolean intersects(double vx, double vy, double vw, double vh) {
        return x < vx + vw && x + width > vx
            && y < vy + vh && y + height > vy;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }

    public boolean isActive() { return active; }

    protected void deactivate() { active = false; }

    /** Used on Restart so obstacles come back. */
    public void reset() { active = true; }
}