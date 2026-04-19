package elte.games.persistance;

import elte.games.enums.CargoType;
import elte.games.enums.VanType;

public class SavedVan {
    public int x;
    public int y;
    public VanType truckType;
    public CargoType cargoType;
    public int currentCargoAmount;
    public SavedRoute assignedRoute; // THE NEW FIELD!
    public int currentStopIndex;
}
