package game.pkg2d;

/**
 * Base class for all vehicles.
 * Pure game logic: no JavaFX classes here, so it can be tested and drawn separately.
 */
public abstract class Vehicle {

    // ---- Fixed vehicle stats ----
    private final String name;
    private final double maxSpeed;      // pixels per second
    private final double acceleration;  // pixels per second^2
    private final double handling;      // turn rate in degrees per second

    // ---- Changing state (all private: encapsulation) ----
    private double speed;
    private double x;
    private double y;
    private double heading;             // degrees, 0 = facing right
    private int lapCount;
    private int currentCheckpoint;
    private boolean finished;
    private double finishTime;

    // ---- Timed effects ----
    private double boostTimeLeft;       // seconds
    private double controlLossTimeLeft; // seconds (oil spill / crash)

    private static final double BOOST_MULTIPLIER = 1.5;
    private static final double FRICTION = 120;        // natural slowdown
    private static final double BRAKE_FACTOR = 2.0;    // brake is stronger than accelerate
    private static final double REVERSE_LIMIT = 0.4;   // max reverse speed = 40% of maxSpeed

    protected Vehicle(String name, double maxSpeed, double acceleration, double handling) {
        this.name = name;
        this.maxSpeed = maxSpeed;
        this.acceleration = acceleration;
        this.handling = handling;
    }

    // ================= Abstract methods (implemented by subclasses) =================

    /** Called when the vehicle hits an obstacle. Each vehicle reacts differently. */
    public abstract void onCollision();

    /** Short text describing the vehicle's special behavior (for the selection screen). */
    public abstract String getSpecialEffect();

    // ================= Movement =================

    /**
     * Called every frame by the game loop.
     *
     * @param dt         time since last frame, in seconds
     * @param accelerate true if the accelerate key is pressed
     * @param brake      true if the brake/reverse key is pressed
     * @param steer      -1 = left, 0 = straight, +1 = right
     */
    public void update(double dt, boolean accelerate, boolean brake, int steer) {
        // Timers
        if (boostTimeLeft > 0) boostTimeLeft = Math.max(0, boostTimeLeft - dt);
        if (controlLossTimeLeft > 0) controlLossTimeLeft = Math.max(0, controlLossTimeLeft - dt);

        boolean hasControl = controlLossTimeLeft <= 0;
        double currentMax = getEffectiveMaxSpeed();

        // Speed changes gradually (never jumps to max speed)
        if (hasControl && accelerate) {
            speed += acceleration * dt;
        } else if (hasControl && brake) {
            speed -= acceleration * BRAKE_FACTOR * dt;
        } else {
            // coasting: friction pulls speed toward 0
            if (speed > 0) speed = Math.max(0, speed - FRICTION * dt);
            else if (speed < 0) speed = Math.min(0, speed + FRICTION * dt);
        }

        // Limits (after a boost ends, speed above the normal max drops back gradually)
        if (speed > currentMax) {
            speed = Math.max(currentMax, speed - acceleration * 2 * dt);
        }
        double reverseMax = -maxSpeed * REVERSE_LIMIT;
        if (speed < reverseMax) speed = reverseMax;

        // Steering: depends on handling, and only works while moving. No steering during oil / control loss.
        if (hasControl && steer != 0) {
            double speedFactor = Math.min(1.0, Math.abs(speed) / (maxSpeed * 0.3));
            double direction = speed >= 0 ? 1 : -1; // reversed steering when going backwards
            heading += steer * handling * speedFactor * direction * dt;
            heading = ((heading % 360) + 360) % 360;
        }

        // Move in the direction the vehicle is facing
        double rad = Math.toRadians(heading);
        x += Math.cos(rad) * speed * dt;
        y += Math.sin(rad) * speed * dt;
    }

    // ================= Effects used by TrackObjects =================

    /** Reduces speed by a fraction (0.0 - 1.0), e.g. 0.3 = lose 30% of current speed. */
    public void reduceSpeedByFraction(double fraction) {
        speed *= (1.0 - Math.max(0, Math.min(1, fraction)));
    }

    /** Gives a temporary speed boost for the given duration (seconds). */
    public void applyBoost(double seconds) {
        boostTimeLeft = Math.max(boostTimeLeft, seconds);
    }

    /** Vehicle slides in its current direction without steering/accelerating for the given time. */
    public void loseControl(double seconds) {
        controlLossTimeLeft = Math.max(controlLossTimeLeft, seconds);
    }

    /** Used for walls / off-track grass: slows the vehicle down. */
    public void applyDrag(double dt, double strength) {
        speed -= speed * strength * dt;
    }

    /** Pushes the vehicle back to a previous valid position (wall collision). */
    public void stopAndSetPosition(double newX, double newY) {
        this.x = newX;
        this.y = newY;
        this.speed = 0;
    }

    // ================= Race progress =================

    public void incrementLap() { lapCount++; }

    public void advanceCheckpoint() {
     currentCheckpoint++;
    }

    public void resetCheckpointProgress() { currentCheckpoint = 0; }

    public void finishRace(double time) {
        finished = true;
        finishTime = time;
        speed = 0;
    }

    /** Puts the vehicle at the start of the race (used for Restart). */
    public void reset(double startX, double startY, double startHeading) {
        x = startX;
        y = startY;
        heading = startHeading;
        speed = 0;
        lapCount = 0;
        currentCheckpoint = 0;
        finished = false;
        finishTime = 0;
        boostTimeLeft = 0;
        controlLossTimeLeft = 0;
    }

    // ================= Getters / controlled setters =================

    public String getName() { return name; }
    public double getMaxSpeed() { return maxSpeed; }
    public double getAcceleration() { return acceleration; }
    public double getHandling() { return handling; }

    public double getSpeed() { return speed; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getHeading() { return heading; }
    public int getLapCount() { return lapCount; }
    public int getCurrentCheckpoint() { return currentCheckpoint; }
    public boolean isFinished() { return finished; }
    public double getFinishTime() { return finishTime; }
    public boolean isBoosted() { return boostTimeLeft > 0; }
    public boolean hasControl() { return controlLossTimeLeft <= 0; }

    public double getEffectiveMaxSpeed() {
        return isBoosted() ? maxSpeed * BOOST_MULTIPLIER : maxSpeed;
    }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void setHeading(double degrees) {
        this.heading = ((degrees % 360) + 360) % 360;
    }

    @Override
    public String toString() {
        return name;
    }
}
