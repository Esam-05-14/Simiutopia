package elte.games.model.core.Transport;

import elte.games.enums.CargoType;
import elte.games.enums.TransactionType;
import elte.games.model.core.GameModel;
import elte.games.model.core.map.City;
import elte.games.model.core.map.Facility;
import elte.games.util.DebugLog;

public class Bus extends Vehicle {
    private int passengerCount;
    private int maxPassengers = 40;

    public Bus(int startX, int startY) {
        super(startX, startY);
        this.passengerCount = 0;
    }

    @Override
    public boolean canCarry(CargoType type) {
        return type == CargoType.PASSENGERS;
    }

    // Buses don't care about facilities
    @Override
    public boolean isFacilityRelated(Facility facility) {
        return false;
    }

    @Override
    public void interactWithFacility(Facility facility, GameModel model) {
        return;
    }
    @Override
    public boolean isCityRelated(City city) {
        return true; // Buses ALWAYS care about cities!
    }

    @Override
    public void interactWithCity(City city, GameModel model) {
        // 1. Unload passengers first
        if (passengerCount > 0) {
            int droppedOff = passengerCount;
            city.acceptPassengers(droppedOff);
            unloadPassengers(droppedOff);

            // --- NEW: THE MONEY MAKER! ---
            long TICKET_PRICE = 20L; // Every passenger pays $20 for the ride
            long totalRevenue = droppedOff * TICKET_PRICE;

            // Add the income to the bank!
            // (Note: Replace DELIVERY_INCOME with TICKET_SALES if you add it to your enum)
            model.getEconomy().addIncome(totalRevenue, TransactionType.TICKET_SALES);
            // -----------------------------

            DebugLog.debug("Bus dropped off " + droppedOff + " passengers at " + city.getName() + " and earned $" + totalRevenue);
        }

        // 2. Load new passengers
        int spaceLeft = maxPassengers - passengerCount;
        if (spaceLeft > 0) {
            int boarded = city.providePassengers(spaceLeft);
            loadPassengers(boarded);

            if (boarded > 0) {
                DebugLog.debug("Bus picked up " + boarded + " passengers from " + city.getName());
            }
        }
    }

    public void loadPassengers(int amt) {
        passengerCount = Math.min(maxPassengers, passengerCount + amt);
    }

    public void unloadPassengers(int amt) {
        passengerCount -= amt;
        if (passengerCount < 0) passengerCount = 0;
    }

    public float getOccupancy() {
        if (maxPassengers == 0) return 0f;
        return (float) passengerCount / maxPassengers;
    }

    public int getPassengerCount() { return passengerCount; }
    public int getMaxPassengers() { return maxPassengers; }
}
