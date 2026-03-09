package elte.games.model.core.Transport;

import elte.games.model.core.enums.*;

public class Bus extends Vehicle {
    private int passengerCount;
    private int maxPassengers;
    public Bus(){}
    @Override
    public boolean canCarry(CargoType type) {
        return type == CargoType.PASSENGERS;
    }

    public void loadPassengers(int amt) { passengerCount = Math.min(maxPassengers, passengerCount + amt); }
    public void unloadPassengers(int amt) { passengerCount -= amt; }
    public float getOccupancy() { return (float) passengerCount / maxPassengers; }
}
