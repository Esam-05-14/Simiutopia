package elte.games.model.core.Transport;
import elte.games.model.core.enums.CargoType;
import elte.games.model.core.enums.VehicleState;
import java.util.List;

public abstract class Vehicle {
    protected int id;
    protected float speed;
    protected float price;
    protected int capacity;
    protected float maintenanceCost;
    protected float progress; // 0 to 1
    protected Route currentRoute;
    protected int routeIndex;
    protected VehicleState state;
    protected int health;
    protected float age;

    public abstract boolean canCarry(CargoType type);

    public void update(float delta) {
        //movement logic
    }
}

