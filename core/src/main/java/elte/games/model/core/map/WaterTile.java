package elte.games.model.core.map;
import elte.games.model.core.enums.TileType;

public class WaterTile extends Tile {
    private boolean isDeep;


    public boolean isBridgeable() { return !isDeep; }
    @Override public boolean isBuildable() { return false; }
    @Override public int getBuildCost() { return 0; } // N/A

    public WaterTile(int gridX, int gridY, boolean isDeep) {
        super(gridX, gridY, TileType.WATER);
        this.isDeep = isDeep;
    }

    public boolean isDeep() { return isDeep; }
    public void setDeep(boolean isDeep) { this.isDeep = isDeep; }
}
