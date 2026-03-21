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
import elte.games.model.core.map.RoadTile;
import elte.games.model.core.map.WaterTile;
import elte.games.model.core.map.ForestTile;
import elte.games.model.core.map.Tile;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class WorldRenderer {
    private final SpriteBatch batch;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final Map<String, Texture> textures;

    private final float TILE_WIDTH = 128f;
    private final float TILE_HEIGHT = 64f;

    public WorldRenderer() {
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        viewport = new ExtendViewport(800, 600, camera);
        textures = new HashMap<>();

        loadTextures();
    }

    private void loadTextures() {
        String[] mapTextures = {
            "grass", "water", "dirt", "sand", "forest_1_trees",
            "road_straight_ns", "road_straight_we",
            "road_curve_ne", "road_curve_nw", "road_curve_se", "road_curve_sw",
            "road_t_nwe", "road_t_sen", "road_t_swe", "road_t_swn", "road_4way"
        };

        for (String name : mapTextures) {
            FileHandle fh = Gdx.files.internal("landscapes/" + name + ".png");
            if (fh.exists()) textures.put(name, new Texture(fh));
        }

        String[] vehicleTextures = {
            "truckRed1_e", "truckRed1_n", "truckRed1_s", "truckRed1_w",
            "truckRed1_ne", "truckRed1_nw", "truckRed1_se", "truckRed1_sw"
        };

        for (String name : vehicleTextures) {
            FileHandle fh = Gdx.files.internal("vehicles/" + name + ".png");
            if (fh.exists()) textures.put(name, new Texture(fh));
        }
    }

    public void render(GameModel model, float delta) {
        camera.update();
        batch.setProjectionMatrix(camera.combined);

        batch.begin();

        elte.games.model.core.map.Map gameMap = model.getMap();
        if (gameMap != null && gameMap.getTiles() != null) {
            for (int x = gameMap.getWidth() - 1; x >= 0; x--) {
                for (int y = gameMap.getHeight() - 1; y >= 0; y--) {
                    Tile tile = gameMap.getTile(x, y);
                    if (tile == null) continue;

                    Vector2 screenPos = gridToIso(x, y);
                    Texture texToDraw = textures.get("grass");

                    if (tile instanceof RoadTile) {
                        texToDraw = determineRoadTexture((RoadTile) tile);
                    } else if (tile instanceof WaterTile) {
                        texToDraw = textures.get("water");
                    } else if (tile instanceof ForestTile) {
                        texToDraw = textures.get("forest_1_trees");
                    }

                    if (texToDraw != null) {
                        batch.draw(texToDraw, screenPos.x, screenPos.y);
                    }
                }
            }
        }

        if (model.getVehicles() != null) {
            for (elte.games.model.core.Transport.Vehicle v : model.getVehicles()) {

                float drawX = v.currentX + (v.targetX - v.currentX) * v.progress;
                float drawY = v.currentY + (v.targetY - v.currentY) * v.progress;

                Vector2 truckPos = gridToIso(drawX, drawY);

                // Fetch the correctly rotated texture!
                String texName = getVehicleTextureName(v);
                Texture truckTex = textures.get(texName);

                if (truckTex != null) {
                    batch.draw(truckTex, truckPos.x, truckPos.y + (TILE_HEIGHT / 4f));
                }
            }
        }

        batch.end();
    }

    private String getVehicleTextureName(elte.games.model.core.Transport.Vehicle v) {
        Direction dir = v.getCurrentHeading();
        if (dir == null) return "truckRed1_se"; // Default parked direction

        if (dir == Direction.EAST) return "truckRed1_ne";
        if (dir == Direction.WEST) return "truckRed1_sw";
        if (dir == Direction.SOUTH) return "truckRed1_nw";
        if (dir == Direction.NORTH) return "truckRed1_se";

        return "truckRed1_se";
    }

    private Texture determineRoadTexture(RoadTile road) {
        Set<Direction> conns = road.getConnections();
        String textureName = "road_straight_we";

        int count = conns.size();

        if (count == 0 || count == 1) {
            if (conns.contains(Direction.NORTH) || conns.contains(Direction.SOUTH)) {
                textureName = "road_straight_ns";
            } else {
                textureName = "road_straight_we";
            }
        } else if (count == 2) {
            if (conns.contains(Direction.NORTH) && conns.contains(Direction.SOUTH)) {
                textureName = "road_straight_ns";
            } else if (conns.contains(Direction.EAST) && conns.contains(Direction.WEST)) {
                textureName = "road_straight_we";
            } else if (conns.contains(Direction.NORTH) && conns.contains(Direction.EAST)) {
                textureName = "road_curve_nw";
            } else if (conns.contains(Direction.NORTH) && conns.contains(Direction.WEST)) {
                textureName = "road_curve_sw";
            } else if (conns.contains(Direction.SOUTH) && conns.contains(Direction.EAST)) {
                textureName = "road_curve_ne";
            } else if (conns.contains(Direction.SOUTH) && conns.contains(Direction.WEST)) {
                textureName = "road_curve_se";
            }
        } else if (count == 3) {
            if (!conns.contains(Direction.SOUTH)) textureName = "road_t_swe";
            if (!conns.contains(Direction.WEST))  textureName = "road_t_swn";
            if (!conns.contains(Direction.NORTH)) textureName = "road_t_nwe";
            if (!conns.contains(Direction.EAST))  textureName = "road_t_sen";
        } else if (count == 4) {
            textureName = "road_4way";
        }

        return textures.get(textureName);
    }

    public void resize(int width, int height) {
        viewport.update(width, height, false);
        camera.position.set(0, 300, 0);
        camera.zoom = 1.0f;
        camera.update();
    }

    public Vector2 gridToIso(float gridX, float gridY) {
        float screenX = (gridX - gridY) * (TILE_WIDTH / 2f);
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

    public OrthographicCamera getCamera() { return camera; }
    public Viewport getViewport() { return viewport; }
    public SpriteBatch getBatch() { return batch; }

    public void dispose() {
        batch.dispose();
        for (Texture tex : textures.values()) {
            tex.dispose();
        }
    }
}
