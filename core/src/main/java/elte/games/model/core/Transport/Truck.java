package elte.games.model.core.Transport;

import elte.games.model.core.enums.*;

public class Truck extends Vehicle {
    private CargoType allowedCargo;
    private int currentCargoAmt;
    private TruckType type;
    public Truck(){}
    @Override
    public boolean canCarry(CargoType type) {
        return this.allowedCargo == type;
    }

    public void takeCargo(int amount) { currentCargoAmt += amount; }
    public void deliverCargo(int amount) { currentCargoAmt -= amount; }
    public void unload(Stop stop) { stop.unloadCargo(this); }
}
