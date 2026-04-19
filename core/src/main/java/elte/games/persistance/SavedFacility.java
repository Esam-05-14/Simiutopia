package elte.games.persistance;


import elte.games.enums.FacilityType;

public class SavedFacility {
    public int rootX, rootY; // The top-left corner of the facility
    public FacilityType type;
    public int currentInputAmount;
    public int currentOutputAmount;
    public float productionTimer;
}
