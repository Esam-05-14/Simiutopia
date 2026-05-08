package elte.games.view;

import com.badlogic.gdx.math.Vector2;

public final class IsoMath {
    public static final float TILE_WIDTH = 132f;
    public static final float TILE_HEIGHT = 66f;

    private static final float HALF_TILE_WIDTH = TILE_WIDTH / 2f;
    private static final float HALF_TILE_HEIGHT = TILE_HEIGHT / 2f;

    private IsoMath() {
    }

    public static Vector2 gridToIso(float gridX, float gridY) {
        float screenX = (gridX - gridY) * HALF_TILE_WIDTH;
        float screenY = (gridX + gridY) * HALF_TILE_HEIGHT;
        return new Vector2(screenX, screenY);
    }

    public static Vector2 worldToGridFloor(float worldX, float worldY, float offsetX, float offsetY) {
        Vector2 grid = worldToGrid(worldX - offsetX, worldY - offsetY);
        return new Vector2((int) Math.floor(grid.x), (int) Math.floor(grid.y));
    }

    public static Vector2 worldToGridRoundedTileCenter(float worldX, float worldY) {
        Vector2 grid = worldToGrid(worldX - HALF_TILE_WIDTH, worldY - HALF_TILE_HEIGHT);
        return new Vector2((int) Math.round(grid.x), (int) Math.round(grid.y));
    }

    public static TileBounds visibleTileBounds(
        Vector2 bottomLeft,
        Vector2 bottomRight,
        Vector2 topLeft,
        Vector2 topRight,
        int mapWidth,
        int mapHeight,
        int tileMargin
    ) {
        if (mapWidth <= 0 || mapHeight <= 0) {
            return new TileBounds(0, -1, 0, -1);
        }

        Vector2 gridBottomLeft = worldToGrid(bottomLeft.x, bottomLeft.y);
        Vector2 gridBottomRight = worldToGrid(bottomRight.x, bottomRight.y);
        Vector2 gridTopLeft = worldToGrid(topLeft.x, topLeft.y);
        Vector2 gridTopRight = worldToGrid(topRight.x, topRight.y);

        float minGridX = Math.min(
            Math.min(gridBottomLeft.x, gridBottomRight.x),
            Math.min(gridTopLeft.x, gridTopRight.x)
        );
        float maxGridX = Math.max(
            Math.max(gridBottomLeft.x, gridBottomRight.x),
            Math.max(gridTopLeft.x, gridTopRight.x)
        );
        float minGridY = Math.min(
            Math.min(gridBottomLeft.y, gridBottomRight.y),
            Math.min(gridTopLeft.y, gridTopRight.y)
        );
        float maxGridY = Math.max(
            Math.max(gridBottomLeft.y, gridBottomRight.y),
            Math.max(gridTopLeft.y, gridTopRight.y)
        );

        int margin = Math.max(0, tileMargin);
        int minX = Math.max(0, (int) Math.floor(minGridX) - margin);
        int maxX = Math.min(mapWidth - 1, (int) Math.ceil(maxGridX) + margin);
        int minY = Math.max(0, (int) Math.floor(minGridY) - margin);
        int maxY = Math.min(mapHeight - 1, (int) Math.ceil(maxGridY) + margin);

        return new TileBounds(minX, maxX, minY, maxY);
    }

    private static Vector2 worldToGrid(float worldX, float worldY) {
        float gridX = (worldX / HALF_TILE_WIDTH + worldY / HALF_TILE_HEIGHT) / 2f;
        float gridY = (worldY / HALF_TILE_HEIGHT - worldX / HALF_TILE_WIDTH) / 2f;
        return new Vector2(gridX, gridY);
    }

    public static final class TileBounds {
        public final int minX;
        public final int maxX;
        public final int minY;
        public final int maxY;

        public TileBounds(int minX, int maxX, int minY, int maxY) {
            this.minX = minX;
            this.maxX = maxX;
            this.minY = minY;
            this.maxY = maxY;
        }
    }
}
