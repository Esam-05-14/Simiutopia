package elte.games.model.core.Transport;

import elte.games.model.core.enums.*;

public class Truck extends Vehicle {
    private CargoType allowedCargo;
    private int currentCargoAmt;
    private TruckType type;

    // --- FIX: Use 'int' for the grid, and call super()! ---
    public Truck(int startX, int startY) {
        super(startX, startY); // The Vehicle class handles all the starting math now!

        // We can set some safe defaults here
        this.currentCargoAmt = 0;
    }

    @Override
    public boolean canCarry(CargoType type) {
        return this.allowedCargo == type;
    }

    public void takeCargo(int amount) { currentCargoAmt += amount; }
    public void deliverCargo(int amount) { currentCargoAmt -= amount; }
    public void unload(Stop stop) { stop.unloadCargo(this); }
}
