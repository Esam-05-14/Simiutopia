package elte.games.persistance;


import elte.games.enums.FacilityType;

public class SavedFacility {
    public int rootX, rootY; // How we find the factory on the generated map
    public FacilityType type;
    public int currentInputAmount;
    public int currentOutputAmount;
    public float productionTimer;
}
