package elte.games.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import elte.games.model.core.GameModel;
import elte.games.model.core.enums.Direction;
import elte.games.model.core.enums.FacilityType;
import elte.games.model.core.map.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class WorldRenderer {

    private SpriteBatch batch;
    private OrthographicCamera camera;
    private Viewport viewport;
    private Map<String, Texture> textures;

    private final float TILE_WIDTH  = 132f;
    private final float TILE_HEIGHT = 66f;

    public WorldRenderer() {
        batch    = new SpriteBatch();
        camera   = new OrthographicCamera();
        viewport = new ExtendViewport(800, 600, camera);
        textures = new HashMap<>();
        loadTextures();
    }

    // -------------------------------------------------------------------------
    //  Texture loading — reads every PNG dynamically from the folders
    // -------------------------------------------------------------------------
    private void loadTextures() {
        loadFolder("landscapes");
        loadFolder("buildings");
        loadFolder("vehicles"); // Added the vehicles folder so trucks work!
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
        if (gameMap != null && gameMap.getTiles() != null) {
            Tile[][] tiles     = gameMap.getTiles();
            int      mapWidth  = gameMap.getWidth();
            int      mapHeight = gameMap.getHeight();

            // 1. Draw the Base Tiles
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

            // 2. Draw the Road Build Preview Shadow
            java.util.List<Vector2> preview = gameMap.getPreviewPath();
            if (preview != null && !preview.isEmpty()) {
                batch.setColor(1f, 1f, 1f, 0.5f); // 50% opacity
                Texture shadowTex = get("road_straight_we");

                for (Vector2 p : preview) {
                    Vector2 screenPos = gridToIso(p.x, p.y);
                    batch.draw(shadowTex, screenPos.x, screenPos.y);
                }
                batch.setColor(1f, 1f, 1f, 1f); // Reset color
            }
        }

        // 3. Draw the Vehicles (Trucks)
        if (model.getVehicles() != null) {
            for (elte.games.model.core.Transport.Vehicle v : model.getVehicles()) {
                float drawX = v.currentX + (v.targetX - v.currentX) * v.progress;
                float drawY = v.currentY + (v.targetY - v.currentY) * v.progress;

                Vector2 truckPos = gridToIso(drawX, drawY);
                String texName = getVehicleTextureName(v);
                Texture truckTex = get(texName);

                if (truckTex != null) {
                    batch.draw(truckTex, truckPos.x, truckPos.y + (TILE_HEIGHT / 4f));
                }
            }
        }

        batch.end();
    }

    // -------------------------------------------------------------------------
    //  Texture selection
    // -------------------------------------------------------------------------
    private Texture pickTexture(Tile tile, int x, int y, Tile[][] tiles, int w, int h) {

        // Advanced logic routing
        if (tile instanceof RoadTile)    return determineRoadTexture((RoadTile) tile);
        if (tile instanceof BridgeTile)  return pickBridgeTexture((BridgeTile) tile);
        if (tile instanceof CityTile)    return pickCityTexture((CityTile) tile, x, y);
        if (tile instanceof FacilityTile) return pickFacilityTexture((FacilityTile) tile, x, y);

        // Simple lookups
        if (tile instanceof WaterTile)   return get("water");
        if (tile instanceof ForestTile) {
            int count = ((ForestTile) tile).getTreeCount();
            return get("forest_" + count + "_trees");
        }

        return get("grass"); // Default
    }

    private Texture pickCityTexture(CityTile ct, int x, int y) {
        java.util.List<Tile> cityTiles = ct.getCity().getTiles();
        if (cityTiles.isEmpty()) return get("sand");

        Tile corner  = cityTiles.get(0);
        int  centreX = corner.getGridX() + 1;
        int  centreY = corner.getGridY() + 1;

        if (x == centreX && y == centreY) {
            int buildingIndex = ((ct.getCity().getId() - 1) % 4) + 1;
            Texture bld = get("building" + buildingIndex);
            return (bld != null) ? bld : get("sand");
        }
        return get("sand");
    }

    private Texture pickFacilityTexture(FacilityTile ft, int x, int y) {
        java.util.List<Tile> facTiles = ft.getFacility().getTiles();
        if (facTiles.isEmpty()) return get("dirt");

        Tile corner = facTiles.get(0);
        if (x == corner.getGridX() && y == corner.getGridY()) {
            switch (ft.getFacility().getType()) {
                case PAPER_FACTORY: return get("paper_factory");
                case STEEL_FACTORY: return get("steel_factory");
                case WOOD_FACTORY:  return get("wood_factory");
                default:            return get("building4");
            }
        }
        return get("dirt");
    }

    private Texture pickBridgeTexture(BridgeTile bt) {
        String typeName = bt.getBridgeType().name().toLowerCase();
        String direction = bt.isHorizontal() ? "we" : "ns";
        String textureName = "bridge_" + typeName + "_" + direction;

        Texture tex = get(textureName);
        if (tex == null) {
            return get("bridge_we");
        }
        return tex;
    }

    private Texture determineRoadTexture(RoadTile road) {
        Set<Direction> conns = road.getConnections();
        String textureName = "road_straight_we";
        int count = conns.size();

        if (count == 0 || count == 1) {
            if (conns.contains(Direction.NORTH) || conns.contains(Direction.SOUTH)) textureName = "road_straight_ns";
            else textureName = "road_straight_we";
        } else if (count == 2) {
            if (conns.contains(Direction.NORTH) && conns.contains(Direction.SOUTH)) textureName = "road_straight_ns";
            else if (conns.contains(Direction.EAST) && conns.contains(Direction.WEST)) textureName = "road_straight_we";

                // --- THE FIX: Rotated the curve names to match the Isometric Grid ---
            else if (conns.contains(Direction.EAST) && conns.contains(Direction.NORTH)) textureName = "road_curve_nw"; // Top Corner
            else if (conns.contains(Direction.NORTH) && conns.contains(Direction.WEST)) textureName = "road_curve_sw"; // Left Corner
            else if (conns.contains(Direction.WEST) && conns.contains(Direction.SOUTH)) textureName = "road_curve_se"; // Bottom Corner
            else if (conns.contains(Direction.SOUTH) && conns.contains(Direction.EAST)) textureName = "road_curve_ne"; // Right Corner
            // --------------------------------------------------------------------

        } else if (count == 3) {
            if (!conns.contains(Direction.SOUTH)) textureName = "road_t_nwe";
            if (!conns.contains(Direction.WEST))  textureName = "road_t_sen";
            if (!conns.contains(Direction.NORTH)) textureName = "road_t_swe";
            if (!conns.contains(Direction.EAST))  textureName = "road_t_swn";
        } else if (count == 4) {
            textureName = "road_4way";
        }
        return get(textureName);
    }

    private String getVehicleTextureName(elte.games.model.core.Transport.Vehicle v) {
        Direction dir = v.getCurrentHeading();
        if (dir == null) return "truckRed1_se";
        if (dir == Direction.EAST) return "truckRed1_ne";
        if (dir == Direction.WEST) return "truckRed1_sw";
        if (dir == Direction.SOUTH) return "truckRed1_nw";
        if (dir == Direction.NORTH) return "truckRed1_se";
        return "truckRed1_se";
    }

    private Texture get(String key) {
        return textures.getOrDefault(key, null);
    }

    // -------------------------------------------------------------------------
    //  Coordinate conversion & Viewport
    // -------------------------------------------------------------------------
    public Vector2 gridToIso(float gridX, float gridY) {
        float screenX = (gridX - gridY) * (TILE_WIDTH  / 2f);
        float screenY = (gridX + gridY) * (TILE_HEIGHT / 2f);
        return new Vector2(screenX, screenY);
    }

    public Vector2 isoToGrid(float screenX, float screenY) {
        Vector3 worldCoords = viewport.unproject(new Vector3(screenX, screenY, 0));
        float offsetX = worldCoords.x - (TILE_WIDTH / 2f);
        float offsetY = worldCoords.y - (TILE_HEIGHT / 2f);
        float halfWidth = TILE_WIDTH / 2f;
        float halfHeight = TILE_HEIGHT / 2f;
        float gridX = (offsetX / halfWidth + offsetY / halfHeight) / 2f;
        float gridY = (offsetY / halfHeight - offsetX / halfWidth) / 2f;
        return new Vector2((int) Math.round(gridX), (int) Math.round(gridY));
    }

    public void resize(int width, int height) {
        viewport.update(width, height, false);
        camera.position.set(640, 2240, 0);
        camera.zoom = 1.5f;
        camera.update();
    }

    public OrthographicCamera getCamera() { return camera; }
    public Viewport getViewport() { return viewport; }
    public SpriteBatch getBatch()         { return batch; }

    public void dispose() {
        batch.dispose();
        for (Texture tex : textures.values()) tex.dispose();
    }
}
