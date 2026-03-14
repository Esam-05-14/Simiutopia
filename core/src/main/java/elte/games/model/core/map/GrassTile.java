package elte.games.model.core.map;

public class GrassTile extends Tile {
    public GrassTile(int gridX, int gridY) {
        super(gridX, gridY, elte.games.model.core.enums.TileType.GRASS);
    }
    @Override
    public boolean isBuildable() { return true; }
    @Override
    public int getBuildCost() { return 10; }
}
