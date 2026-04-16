package elte.games.model.core.map;

import elte.games.enums.TileType;

public class ForestTile extends Tile {
    private int treeCount = 1;
    private boolean isCleared;
    private int daysWaiting = 0;

    public ForestTile(int gridX, int gridY) {
        super(gridX, gridY, TileType.FOREST);
    }

    public void grow() {
        if(!isCleared && treeCount < 4){
            treeCount++;
        }
    }
    public void clear() {
        isCleared = true;
    }
    @Override public boolean isBuildable() { return isCleared; }
    @Override public int getBuildCost() { return 50; }


    public int getTreeCount() { return treeCount; }
    public void setTreeCount(int treeCount) { this.treeCount = treeCount; }
    public boolean isCleared() { return isCleared; }
    public void setCleared(boolean isCleared) { this.isCleared = isCleared; }

    public void addTree() { if (treeCount < 4) treeCount++; }
    public int getDaysWaiting() { return daysWaiting; }
    public void incrementDays() { daysWaiting++; }
    public void resetDays() { daysWaiting = 0; }
}
