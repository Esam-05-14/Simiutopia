package elte.games.model.core.Transport;

import elte.games.enums.CargoType;
import elte.games.enums.TruckType;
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


    public int getCurrentCargoAmt() { return currentCargoAmt; }
    public int getMaxCapacity() { return maxCapacity; }
    public CargoType getAllowedCargo() { return allowedCargo; }
    public TruckType getTruckType() { return type; }
    public  void cheatFillCargo(){
        this.currentCargoAmt = 50;
    }

    public void setCurrentCargo(int currentCargoAmount) {
        currentCargoAmount = currentCargoAmount;
    }
}
