package game.pkg2d;

public class SportsCar extends Vehicle {

    public SportsCar() {
        super("Sports Car", 400, 250, 120);
    }

    @Override
    public void onCollision() {
        reduceSpeedByFraction(0.4);
        loseControl(0.8); // loses more control after hitting an obstacle
    }

    @Override
    public String getSpecialEffect() {
        return "Loses more control after hitting an obstacle";
    }
}