package elte.games.model.core.Transport;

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

    @Override
    public void interactWithFacility(Facility facility){
        if (facility == null || allowedCargo == null)return;
        //unload first
        if(currentCargoAmt > 0){
            int droppedOff = facility.acceptDelivery(allowedCargo, currentCargoAmt);
            currentCargoAmt -= droppedOff;
            if (droppedOff > 0){
                System.out.println(type + " dropped off " + droppedOff + " " + allowedCargo + " at " + facility.getName());
            }
        }
        //load second
        if(currentCargoAmt < maxCapacity){
            int spaceLeft = maxCapacity  - currentCargoAmt;
            int pickedUp = facility.provideCargo(allowedCargo, spaceLeft);
            currentCargoAmt += pickedUp;

            if (pickedUp > 0) {
                System.out.println(type + " picked up " + pickedUp + " " + allowedCargo + " at " + facility.getName());
            }
        }
    }
}
