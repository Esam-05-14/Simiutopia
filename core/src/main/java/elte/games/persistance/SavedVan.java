package elte.games.persistance;

import elte.games.enums.CargoType;
import elte.games.enums.VanType;

public class SavedVan {
    public int x;
    public int y;
    public VanType vanType;
    public CargoType cargoType;
    public int currentCargoAmount;
    public String vehicleLevel;
    public String assignedRouteName; // THE NEW FIELD!
    public int currentStopIndex;
}
