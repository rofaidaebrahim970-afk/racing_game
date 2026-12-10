package game.pkg2d;

public class Truck extends Vehicle {

    public Truck() {
        super("Truck", 250, 120, 80);
    }

    @Override
    public void onCollision() {
        reduceSpeedByFraction(0.1); // obstacles slow it down much less
    }

    @Override
    public String getSpecialEffect() {
        return "Obstacles slow it down much less";
    }
}