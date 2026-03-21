package elte.games.model.core.Transport;

import elte.games.model.core.enums.*;

public class Truck extends Vehicle {
    private CargoType allowedCargo;
    private int currentCargoAmt;
    private TruckType type;

    public Truck(float startX, float startY) {
        this.currentX = startX;
        this.currentY = startY;
        // FIX: Stay completely still when spawning! Do not drive into trees!
        this.targetX = startX;
        this.targetY = startY;
        this.progress = 0f;
    }

    @Override
    public boolean canCarry(CargoType type) {
        return this.allowedCargo == type;
    }

    public void takeCargo(int amount) { currentCargoAmt += amount; }
    public void deliverCargo(int amount) { currentCargoAmt -= amount; }
    public void unload(Stop stop) { stop.unloadCargo(this); }
}
