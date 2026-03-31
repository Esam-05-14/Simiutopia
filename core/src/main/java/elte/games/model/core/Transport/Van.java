package elte.games.model.core.Transport;

import elte.games.model.core.enums.*;

public class Van extends Vehicle {
    private CargoType allowedCargo;
    private int currentCargoAmt;
    private VanType type;

    // --- FIX: Give the Van its starting coordinates! ---
    public Van(int startX, int startY) {
        super(startX, startY); // Passes the coordinates to the Vehicle superclass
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
