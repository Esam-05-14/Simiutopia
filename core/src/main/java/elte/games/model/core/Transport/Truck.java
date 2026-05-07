package elte.games.model.core.Transport;

import elte.games.enums.CargoType;
import elte.games.enums.TransactionType;
import elte.games.enums.TruckType;
import elte.games.model.core.GameModel;
import elte.games.model.core.map.City;
import elte.games.model.core.map.Facility;

public class Truck extends Vehicle {
    private CargoType allowedCargo;
    private int currentCargoAmt;
    private TruckType type;
    private int maxCapacity;
    // --- FIX: Use 'int' for the grid, and call super()! ---
    public Truck(int startX, int startY, TruckType type, CargoType allowedCargo) {
        super(startX, startY); // The Vehicle class handles all the starting math now!
        this.maxCapacity = 50; // we can decide later if we want to change this
        this.type = type;
        // We can set some safe defaults here
        this.currentCargoAmt = 0;
        this.allowedCargo = allowedCargo;


    }
    @Override
    public boolean isCityRelated(City city) {
        return false;
    }

    @Override
    public void interactWithCity(City city, GameModel model) {
    }

    @Override
    public boolean canCarry(CargoType type) {
        return this.allowedCargo == type;
    }

    @Override
    public boolean isFacilityRelated(Facility facility) {
        if (facility == null || allowedCargo == null) {
            System.out.println("      [Brain] ERROR: Facility or AllowedCargo is NULL!");
            return false;
        }
        System.out.println("      [Brain] Truck is allowed to carry: " + allowedCargo);
        System.out.println("      [Brain] Truck currently holds: " + currentCargoAmt + "/" + maxCapacity);
        System.out.println("      [Brain] Facility NEEDS: " + facility.getInputCargo());
        System.out.println("      [Brain] Facility PRODUCES: " + facility.getOutputCargo());
        // Condition 1: Can we DROP OFF here?
        // (We must have cargo, AND the facility must want our cargo type)

        // Condition 2: Can we PICK UP here?
        // (We must have empty space, AND the facility must produce our cargo type)
        boolean canDropOff = (currentCargoAmt > 0)
            && (facility.getInputCargo() == allowedCargo)
            && (facility.getCurrentInputAmount() < facility.getMaxInputStorage());

        // Can we pick up? (We have empty space + Factory makes it + FACTORY ACTUALLY HAS SOME BUILT)
        boolean canPickUp = (currentCargoAmt < maxCapacity)
            && (facility.getOutputCargo() == allowedCargo)
            && (facility.getCurrentOutputAmount() > 0);
        System.out.println("      [Brain] Can Drop Off? " + canDropOff);
        System.out.println("      [Brain] Can Pick Up? " + canPickUp);
        // If either is true, slam on the brakes!
        return canDropOff || canPickUp;
    }
    // 1. Update the signature to catch the GameModel
    @Override
    public void interactWithFacility(Facility facility, GameModel model){
        if (facility == null || allowedCargo == null) return;

        // UNLOAD FIRST
        if(currentCargoAmt > 0){
            int droppedOff = facility.acceptDelivery(allowedCargo, currentCargoAmt);
            currentCargoAmt -= droppedOff;

            if (droppedOff > 0){
                System.out.println(getTruckType() + " dropped off " + droppedOff + " " + allowedCargo + " at " + facility.getName());

                // --- THE ECONOMY PAYOUT ---
                long payout = calculateDeliveryValue(allowedCargo, droppedOff);
                model.getEconomy().addIncome(payout, TransactionType.CARGO_DELIVERY);
                // --------------------------
            }
        }

        // LOAD SECOND
        if(currentCargoAmt < maxCapacity){
            int spaceLeft = maxCapacity - currentCargoAmt;
            int pickedUp = facility.provideCargo(allowedCargo, spaceLeft);
            currentCargoAmt += pickedUp;

            if (pickedUp > 0) {
                System.out.println(getTruckType() + " picked up " + pickedUp + " " + allowedCargo + " at " + facility.getName());
            }
        }
    }

    // 2. Add the pricing calculator anywhere inside Truck.java
    private long calculateDeliveryValue(CargoType type, int amount) {
        long valuePerUnit = 50L;
        switch (type) {
            case TIN_PAPER:
            case WOOD:
            case IRON:
                valuePerUnit = 100L;
                break;
            case PROCESSED_PAPER:
            case STEEL:
                valuePerUnit = 350L;
                break;
            case FURNITURE:
                valuePerUnit = 800L;
                break;
            default:
                break;
        }
        return valuePerUnit * amount;
    }

    public int getCurrentCargoAmt() { return currentCargoAmt; }
    public int getMaxCapacity() { return maxCapacity; }
    public CargoType getAllowedCargo() { return allowedCargo; }
    public TruckType getTruckType() { return type; }
    public  void cheatFillCargo(){
        this.currentCargoAmt = 50;
    }

    public void setCurrentCargo(int currentCargoAmount) {
        this.currentCargoAmt = Math.max(0, Math.min(currentCargoAmount, maxCapacity));
    }
}
