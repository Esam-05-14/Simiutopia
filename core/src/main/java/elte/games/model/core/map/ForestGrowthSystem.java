package elte.games.model.core.map;

public class ForestGrowthSystem {


    public void update(Map map) {
        int w = map.getWidth();
        int h = map.getHeight();

        // Loop through every tile on the map
        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                Tile tile = map.getTile(x, y);

                if (tile instanceof ForestTile) {
                    processForestGrowth((ForestTile) tile, x, y, map);
                } else if (tile instanceof GrassTile) {
                    // Check if grass can become a forest
                    if (hasNearbyMatureForest(x, y, map)) {
                        // Logic to convert Grass to ForestTile with 0 trees
                        // and start the 2-day timer
                        ForestTile ft = new ForestTile(x, y);
                        map.setTile(x,y,ft);
                    }
                }
            }
        }
    }
    private void processForestGrowth(ForestTile forest, int x, int y, Map map) {
        if (forest.getTreeCount() >= 4) return; // Already maxed out

        forest.incrementDays();

        // Rule 1: A tile with 0 trees needs a 4-tree neighbor (Takes 2 Days)
        if (forest.getTreeCount() == 0) {
            if (hasNearbyMatureForest(x, y, map) && forest.getDaysWaiting() >= 2) {
                forest.addTree();
                forest.resetDays();
            }
        }
        // Rule 2: A tile with 1-3 trees grows naturally (Takes 4 Days)
        else if (forest.getTreeCount() > 0 && forest.getDaysWaiting() >= 4) {
            forest.addTree();
            forest.resetDays();
        }
    }

    private boolean hasNearbyMatureForest(int x, int y, Map map) {
        // Check 8 surrounding neighbors for a ForestTile with 4 trees
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx == 0 && dy == 0) continue;
                Tile neighbor = map.getTile(x + dx, y + dy);
                if (neighbor instanceof ForestTile && ((ForestTile) neighbor).getTreeCount() == 4) {
                    return true;
                }
            }
        }
        return false;
    }


}
