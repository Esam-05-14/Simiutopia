package elte.games.model.core.map;

import elte.games.enums.TileType;

public class FacilityTile extends Tile {
    private Facility facility;


    public FacilityTile(int gridX, int gridY, Facility facility) {
        super(gridX, gridY, TileType.FACILITY);
        this.facility = facility;
    }

    @Override public boolean isBuildable() { return false; }
    @Override public int getBuildCost() { return 0; }
    public Facility getFacility() { return facility; }


    public void setFacility(Facility facility) { this.facility = facility; }
}
