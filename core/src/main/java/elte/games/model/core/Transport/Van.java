package elte.games.model.core.Transport;

import elte.games.model.core.GameModel;
import elte.games.model.core.enums.*;
import elte.games.model.core.map.Facility;

public class Van extends Vehicle {
    private CargoType allowedCargo;
    private int currentCargoAmt;
    private VanType type;
    private int maxCapacity;

    // --- FIX: Give the Van its starting coordinates! ---
    public Van(int startX, int startY, VanType type, CargoType allowedCargo) {
        super(startX, startY); // The Vehicle class handles all the starting math now!
        this.maxCapacity = 25; // we can decide later if we want to change this
        this.type = type;
        // We can set some safe defaults here
        this.currentCargoAmt = 0;
        this.allowedCargo = allowedCargo;
    }

    @Override
    public boolean canCarry(CargoType type) {
        return this.allowedCargo == type;
    }

    @Override
    public boolean isFacilityRelated(Facility facility) {
        if (facility == null || allowedCargo == null) return false;

        // Condition 1: Can we DROP OFF here?
        // (We must have cargo, AND the facility must want our cargo type)
        boolean canDropOff = (currentCargoAmt > 0) && (facility.getInputCargo() == allowedCargo);

        // Condition 2: Can we PICK UP here?
        // (We must have empty space, AND the facility must produce our cargo type)
        boolean canPickUp = (currentCargoAmt < maxCapacity) && (facility.getOutputCargo() == allowedCargo);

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
                System.out.println(" dropped off " + droppedOff + " " + allowedCargo + " at " + facility.getName());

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
                System.out.println(" picked up " + pickedUp + " " + allowedCargo + " at " + facility.getName());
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
}
