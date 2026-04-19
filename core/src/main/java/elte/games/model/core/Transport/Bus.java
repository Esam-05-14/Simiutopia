package elte.games.model.core.Transport;

import elte.games.enums.CargoType;
import elte.games.model.core.GameModel;

import elte.games.model.core.map.Facility;

public abstract class Bus extends Vehicle {
    private int passengerCount;
    private int maxPassengers = 40; // Giving it a default capacity so math doesn't break!

    // --- FIX: Ask for X and Y, and pass them to the Vehicle superclass! ---
    public Bus(int startX, int startY) {
        super(startX, startY); // This tells the Vehicle class where to spawn!
        this.passengerCount = 0;
    }

    @Override
    public boolean canCarry(CargoType type) {
        return type == CargoType.PASSENGERS;
    }

    @Override
    public boolean isFacilityRelated(Facility facility) {
        return false;
    }

    @Override
    public void interactWithFacility(Facility facility, GameModel model) {
        return;
    }

    public void loadPassengers(int amt) {
        passengerCount = Math.min(maxPassengers, passengerCount + amt);
    }

    public void unloadPassengers(int amt) {
        passengerCount -= amt;
        if (passengerCount < 0) passengerCount = 0; // Safety check
    }

    public float getOccupancy() {
        if (maxPassengers == 0) return 0f;
        return (float) passengerCount / maxPassengers;
    }

    public int getPassengerCount() {
        return passengerCount;
    }

    public int getMaxPassengers() {
        return maxPassengers;
    }
}
