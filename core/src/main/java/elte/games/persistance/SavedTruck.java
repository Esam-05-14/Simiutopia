package elte.games.persistance;

import elte.games.enums.CargoType;
import elte.games.enums.TruckType;

public class SavedTruck {
    public int x;
    public int y;
    public TruckType truckType;
    public CargoType cargoType;
    public int currentCargoAmount;
    public String vehicleLevel;
    public String assignedRouteName; // THE NEW FIELD!
    public int currentStopIndex;
}
