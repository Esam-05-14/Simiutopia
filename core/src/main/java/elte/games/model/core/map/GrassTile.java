package elte.games.model.core.map;

import elte.games.enums.TileType;

public class GrassTile extends Tile {
    public GrassTile(int gridX, int gridY) {
        super(gridX, gridY, TileType.GRASS);
    }
    @Override
    public boolean isBuildable() { return true; }
    @Override
    public int getBuildCost() { return 10; }
}
