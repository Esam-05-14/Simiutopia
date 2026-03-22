package elte.games.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import elte.games.model.core.GameModel;
import elte.games.model.core.enums.FacilityType;
import elte.games.model.core.map.*;

import java.util.HashMap;
import java.util.Map;

public class WorldRenderer {

    private SpriteBatch batch;
    private OrthographicCamera camera;
    private Map<String, Texture> textures;

    private final float TILE_WIDTH  = 132f;
    private final float TILE_HEIGHT = 66f;

    public WorldRenderer() {
        batch    = new SpriteBatch();
        camera   = new OrthographicCamera();
        textures = new HashMap<>();
        loadTextures();
    }

    // -------------------------------------------------------------------------
    //  Texture loading — reads every PNG from landscapes/ AND buildings/
    // -------------------------------------------------------------------------
    private void loadTextures() {
        loadFolder("landscapes");
        loadFolder("buildings");
    }

    private void loadFolder(String folderName) {
        FileHandle dir = Gdx.files.internal(folderName);
        if (!dir.exists() || !dir.isDirectory()) {
            System.err.println("WARNING: assets/" + folderName + " not found!");
            return;
        }
        for (FileHandle file : dir.list()) {
            if (file.extension().equalsIgnoreCase("png")) {
                textures.put(file.nameWithoutExtension(), new Texture(file));
            }
        }
    }

    // -------------------------------------------------------------------------
    //  Main render
    // -------------------------------------------------------------------------
    public void render(GameModel model, float delta) {
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        elte.games.model.core.map.Map gameMap = model.getMap();
        if (gameMap == null || gameMap.getTiles() == null) {
            batch.end();
            return;
        }

        Tile[][] tiles     = gameMap.getTiles();
        int      mapWidth  = gameMap.getWidth();
        int      mapHeight = gameMap.getHeight();

        for (int y = mapHeight - 1; y >= 0; y--) {
            for (int x = mapWidth - 1; x >= 0; x--) {
                Tile tile = tiles[y][x];
                if (tile == null) continue;

                Texture tex = pickTexture(tile, x, y, tiles, mapWidth, mapHeight);
                if (tex == null) continue;

                Vector2 pos = gridToIso(x, y);
                batch.draw(tex, pos.x, pos.y);
            }
        }

        batch.end();
    }

    // -------------------------------------------------------------------------
    //  Texture selection
    // -------------------------------------------------------------------------
    private Texture pickTexture(Tile tile, int x, int y,
                                Tile[][] tiles, int w, int h) {

        if (tile instanceof RoadTile)    return pickRoadTexture(x, y, tiles, w, h);
        if (tile instanceof WaterTile)   return get("water");
        if (tile instanceof BridgeTile)  return pickBridgeTexture((BridgeTile) tile);

        // Forest — no PNG yet, show dirt as placeholder
        if (tile instanceof ForestTile) {
            int count = ((ForestTile) tile).getTreeCount();
            return get("forest_" + count + "_trees"); // matches forest_1_tree.png etc.
        }

        if (tile instanceof CityTile)    return pickCityTexture((CityTile) tile, x, y);
        if (tile instanceof FacilityTile) return pickFacilityTexture((FacilityTile) tile, x, y);

        return get("grass"); // GrassTile default
    }

    // -------------------------------------------------------------------------
    //  City tile rendering
    //
    //  3x3 block layout:
    //    S S S      S = sand  (city pavement ground, no-build zone)
    //    S B S      B = building image (cycles 1-4 per city ID)
    //    S S S
    // -------------------------------------------------------------------------
    private Texture pickCityTexture(CityTile ct, int x, int y) {
        java.util.List<Tile> cityTiles = ct.getCity().getTiles();
        if (cityTiles.isEmpty()) return get("sand");

        Tile corner  = cityTiles.get(0);
        int  centreX = corner.getGridX() + 1;
        int  centreY = corner.getGridY() + 1;

        if (x == centreX && y == centreY) {
            // Centre tile: pick building image based on city ID, cycles through 1-4
            int buildingIndex = ((ct.getCity().getId() - 1) % 4) + 1;
            Texture bld = get("building" + buildingIndex);
            return (bld != null) ? bld : get("sand");
        }

        // All 8 surrounding tiles: pavement
        return get("sand");
    }

    // -------------------------------------------------------------------------
    //  Facility tile rendering
    //
    //  2x2 block layout:
    //    F D      F = factory image (paper_factory, steel_factory, wood_factory)
    //    D D      D = dirt (industrial ground for the other 3 tiles)
    // -------------------------------------------------------------------------
    private Texture pickFacilityTexture(FacilityTile ft, int x, int y) {
        java.util.List<Tile> facTiles = ft.getFacility().getTiles();
        if (facTiles.isEmpty()) return get("dirt");

        Tile corner = facTiles.get(0);
        if (x == corner.getGridX() && y == corner.getGridY()) {
            // Top-left tile: show the specific factory building
            FacilityType type = ft.getFacility().getType();
            switch (type) {
                case PAPER_FACTORY: return get("paper_factory");
                case STEEL_FACTORY: return get("steel_factory");
                case WOOD_FACTORY:  return get("wood_factory");
                default:            return get("building4");
            }
        }

        // Other 3 tiles of the 2x2 block: industrial ground
        return get("dirt");
    }

    // -------------------------------------------------------------------------
    //  Bridge texture selection
    // -------------------------------------------------------------------------
    private Texture pickBridgeTexture(BridgeTile bt) {
        // Gets "wooden", "concrete", or "suspension"
        String typeName = bt.getBridgeType().name().toLowerCase();

        // Gets "we" (West-East/Horizontal) or "ns" (North-South/Vertical)
        String direction = bt.isHorizontal() ? "we" : "ns";

        // Combines them into strings like "bridge_wooden_we"
        String textureName = "bridge_" + typeName + "_" + direction;

        Texture tex = get(textureName);

        // Fallback just in case you haven't drawn all 6 bridge images yet!
        if (tex == null) {
            return get("bridge_we"); // Falls back to your default
        }

        return tex;
    }

    // -------------------------------------------------------------------------
    //  Road texture selection
    //
    //  Checks which neighbours are roads and picks the right directional sprite.
    //  ne = x+1, sw = x-1, nw = y+1, se = y-1  (isometric directions)
    // -------------------------------------------------------------------------
    private Texture pickRoadTexture(int x, int y, Tile[][] tiles, int w, int h) {
        // Isometric visual mapping
        boolean ne = isRoad(tiles, x + 1, y, w, h);
        boolean sw = isRoad(tiles, x - 1, y, w, h);
        boolean nw = isRoad(tiles, x, y + 1, w, h);
        boolean se = isRoad(tiles, x, y - 1, w, h);

        int connections = (ne ? 1 : 0) + (sw ? 1 : 0) + (nw ? 1 : 0) + (se ? 1 : 0);

        // 4-way intersection
        if (connections == 4) return get("road_4way");

        // T-Junctions (Exact names from assets.txt)
        if (nw && ne && se && !sw) return get("road_t_sen");
        if (ne && se && sw && !nw) return get("road_t_swe");
        if (se && sw && nw && !ne) return get("road_t_swn");
        if (sw && nw && ne && !se) return get("road_t_nwe");

        // Curves (FIXED: Exact names from assets.txt)
        if (ne && nw && !se && !sw) return get("road_curve_nw");
        if (nw && sw && !ne && !se) return get("road_curve_sw");
        if (sw && se && !ne && !nw) return get("road_curve_se");
        if (se && ne && !nw && !sw) return get("road_curve_ne");

        // Straight roads
        if ((nw && se) || (nw && !ne && !sw && !se) || (se && !ne && !sw && !nw)) return get("road_straight_ns");
        return get("road_straight_we");
    }

    private boolean isRoad(Tile[][] tiles, int x, int y, int w, int h) {
        if (x < 0 || x >= w || y < 0 || y >= h) return false;
        return tiles[y][x] instanceof RoadTile;
    }

    private Texture get(String key) {
        return textures.getOrDefault(key, null);
    }

    // -------------------------------------------------------------------------
    //  Coordinate conversion
    // -------------------------------------------------------------------------
    public Vector2 gridToIso(float gridX, float gridY) {
        float screenX = (gridX - gridY) * (TILE_WIDTH  / 2f);
        float screenY = (gridX + gridY) * (TILE_HEIGHT / 2f);
        return new Vector2(screenX, screenY);
    }

    public Vector2 isoToGrid(float screenX, float screenY) {
        // TODO: inverse for mouse picking
        return new Vector2(0, 0);
    }

    // -------------------------------------------------------------------------
    //  LibGDX lifecycle
    // -------------------------------------------------------------------------
    public void resize(int width, int height) {
        camera.setToOrtho(false, width, height);
        camera.position.set(640, 800, 0);
        camera.update();
    }

    public OrthographicCamera getCamera() { return camera; }
    public SpriteBatch getBatch()         { return batch; }

    public void dispose() {
        batch.dispose();
        for (Texture tex : textures.values()) tex.dispose();
    }
}
