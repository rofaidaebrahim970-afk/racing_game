package gameplay;


import gameplay.Vehicle;

public class Bike extends Vehicle {

    public Bike() {
        super("Bike", 320, 180, 170);
    }

    @Override
    public void onCollision() {
        reduceSpeedByFraction(0.6); // hitting an obstacle costs more speed
    }

    @Override
    public String getSpecialEffect() {
        return "Hitting an obstacle costs more speed";
    }
}