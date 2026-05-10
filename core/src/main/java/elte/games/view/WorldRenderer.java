package elte.games.view;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import elte.games.model.core.GameModel;
import elte.games.model.core.Transport.Bus;
import elte.games.model.core.Transport.Stop;
import elte.games.model.core.Transport.Truck;
import elte.games.model.core.Transport.Van;
import elte.games.model.core.Transport.Vehicle;
import elte.games.enums.BridgeType;
import elte.games.enums.Direction;
import elte.games.model.core.map.*;


import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class WorldRenderer {

    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private OrthographicCamera camera;
    private Viewport viewport;
    private Map<String, Texture> textures;

    // Custom dimensions you set!
    private static final float TILE_WIDTH = IsoMath.TILE_WIDTH;
    private static final float TILE_HEIGHT = IsoMath.TILE_HEIGHT;
    private static final int VISIBLE_TILE_MARGIN = 6;
    private static final float CONCRETE_BRIDGE_RENDER_WIDTH = 132f;
    private static final float CONCRETE_BRIDGE_RENDER_HEIGHT = 99f;
    private static final int WOOD_BRIDGE_WE_SRC_X = 190;
    private static final int WOOD_BRIDGE_WE_SRC_Y = 80;
    private static final int WOOD_BRIDGE_NS_SRC_X = 165;
    private static final int WOOD_BRIDGE_NS_SRC_Y = 45;
    private static final int WOOD_BRIDGE_SRC_WIDTH = 300;
    private static final int WOOD_BRIDGE_SRC_HEIGHT = 225;

    // --- SUSPENSION BRIDGE CONSTANTS DELETED ---

    private static final float VEHICLE_ROAD_CENTER_SCREEN_X = 66f;
    private static final float VEHICLE_ROAD_CENTER_SCREEN_Y = 44f;
    private static final float VEHICLE_SPRITE_GROUND_FACTOR_Y = 0.25f;
    private static final float VEHICLE_SPRITE_GROUND_OFFSET_Y_PIXELS = 0f;
    private static final String TRUCK_TEXTURE_BASE = "truckRed1";
    private static final String TRUCK_LEVEL_2_TEXTURE_BASE = "truckBlue";
    private static final String VAN_TEXTURE_BASE = "vanBlack";
    private static final String VAN_LEVEL_2_TEXTURE_BASE = "vanSilver";
    private static final String BUS_TEXTURE_BASE = "busBlue";
    private static final String BUS_LEVEL_2_TEXTURE_BASE = "busGreen";
    private static final String FALLBACK_VEHICLE_TEXTURE_BASE = TRUCK_TEXTURE_BASE;
    private static final String[] VEHICLE_TEXTURE_BASES = {
        TRUCK_TEXTURE_BASE, TRUCK_LEVEL_2_TEXTURE_BASE,
        VAN_TEXTURE_BASE, VAN_LEVEL_2_TEXTURE_BASE,
        BUS_TEXTURE_BASE, BUS_LEVEL_2_TEXTURE_BASE
    };
    private static final String[] VEHICLE_TEXTURE_DIRECTIONS = {
        "e", "n", "s", "w", "ne", "nw", "se", "sw"
    };
    private static final float STOP_WIDTH_TILE_SCALE = 0.22f;
    private static final float STOP_GROUND_BASE_X = 0.50f;
    private static final float STOP_GROUND_BASE_Y = 0.27f;
    private static final float STOP_SIDE_OFFSET_X = 0.26f;
    private static final float STOP_SIDE_OFFSET_Y = 0.08f;
    private static final float STOP_FOOT_FROM_BOTTOM = 0.00f;
    private static final float STOP_GROUND_LIFT_PIXELS = 0f;
    private static final int STOP_ALPHA_THRESHOLD = 12;
    private static final float CITY_FLOOR_HEIGHT_PIXELS = 45f;

    private int stopSrcX = 0;
    private int stopSrcY = 0;
    private int stopSrcWidth = 0;
    private int stopSrcHeight = 0;

    public WorldRenderer() {
        batch    = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        camera   = new OrthographicCamera();
        viewport = new ExtendViewport(800, 600, camera);
        textures = new HashMap<>();
        loadTextures();
        initStopSourceBounds();
    }

    private void loadTextures() {
        String[] landscapes = {
            "grass", "water", "dirt", "sand","farmland", "mine_field",
            "bridge_we", "bridge_ns",
            "woodBridge_we", "woodBridge_ns",
            "metalBridge_we", "metalBridge_ns",
            "forest_1_trees", "forest_2_trees", "forest_3_trees", "forest_4_trees",
            "road_straight_ns", "road_straight_we",
            "road_curve_ne", "road_curve_nw", "road_curve_se", "road_curve_sw",
            "road_t_nwe", "road_t_sen", "road_t_swe", "road_t_swn", "road_4way",
            "coast_water_e", "coast_water_n", "coast_water_s", "coast_water_w",
            "river_ns", "river_sn"
        };
        for (String name : landscapes) {
            FileHandle fh = Gdx.files.internal("landscapes/" + name + ".png");
            if (fh.exists()) textures.put(name, new Texture(fh));
        }

        String[] buildings = {
            "building1", "building2", "building3", "building4",
            "paper_factory", "steel_factory", "wood_factory", "stop","farm", "iron_mine"
        };
        for (String name : buildings) {
            FileHandle fh = Gdx.files.internal("buildings/" + name + ".png");
            if (fh.exists()) textures.put(name, new Texture(fh));
        }

        for (String base : VEHICLE_TEXTURE_BASES) {
            for (String direction : VEHICLE_TEXTURE_DIRECTIONS) {
                String name = base + "_" + direction;
                FileHandle fh = Gdx.files.internal("vehicles/" + name + ".png");
                if (fh.exists()) textures.put(name, new Texture(fh));
            }
        }
        FileHandle truckBlueEast = Gdx.files.internal("vehicles/truckBlue1_e.png");
        if (truckBlueEast.exists()) textures.put("truckBlue1_e", new Texture(truckBlueEast));
    }

    private InputHandler inputHandler;

    public void setInputHandler(InputHandler handler) {
        this.inputHandler = handler;
    }
    public void render(GameModel model, float delta) {
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        elte.games.model.core.map.Map gameMap = model.getMap();
        if (gameMap != null && gameMap.getTiles() != null) {
            Tile[][] tiles     = gameMap.getTiles();
            int      mapWidth  = gameMap.getWidth();
            int      mapHeight = gameMap.getHeight();
            Texture stopTexture = get("stop");
            Map<Long, Stop> stopsByTile = buildStopLookup(gameMap.getStops());
            IsoMath.TileBounds bounds = getVisibleTileBounds(mapWidth, mapHeight);

            // 1. Draw the Base Map Tiles
            for (int y = bounds.maxY; y >= bounds.minY; y--) {
                for (int x = bounds.maxX; x >= bounds.minX; x--) {
                    Tile tile = tiles[y][x];
                    if (tile == null) continue;

                    if (tile instanceof BridgeTile) {
                        Vector2 pos = gridToIso(x, y);
                        drawBridgeTile((BridgeTile) tile, pos);
                    } else {
                        Texture tex = pickTexture(tile, x, y, tiles, mapWidth, mapHeight);
                        if (tex != null) {
                            Vector2 pos = gridToIso(x, y);

                            // --- NEW: STACKING LOGIC FOR CITIES ---
                            if (tile instanceof CityTile) {
                                CityTile ct = (CityTile) tile;
                                int cityId = ct.getCity().getId();

                                // 1. Calculate a deterministic height (1 to 5 floors)
                                // We use a different multiplier so the height pattern looks
                                // different from the texture selection pattern!
                                int heightSeed = (x * 11 + y * 17 + cityId);
                                int floors = (heightSeed % 5) + 1; // Generates 1, 2, 3, 4, or 5

                                // 2. Draw the building stacked!
                                for (int i = 0; i < floors; i++) {
                                    // Offset the Y coordinate upward for each floor
                                    float currentY = pos.y + (i * CITY_FLOOR_HEIGHT_PIXELS);
                                    batch.draw(tex, pos.x, currentY);
                                }
                            }
                            // --- NORMAL DRAWING FOR GRASS/WATER/ROADS ---
                            else {
                                batch.draw(tex, pos.x, pos.y);
                            }
                        }
                    }

                    Stop stop = stopsByTile.get(toTileKey(x, y));
                    if (stop != null && stopTexture != null) {
                        drawStop(stop, stopTexture, gameMap);
                    }
                }
            }

            // 2. AAA BLUEPRINT SHADOW PREVIEW
            java.util.List<Vector2> preview = gameMap.getPreviewPath();
            if (preview != null && !preview.isEmpty()) {
                batch.setColor(1f, 1f, 1f, 0.5f);

                for (int i = 0; i < preview.size(); i++) {
                    Vector2 p = preview.get(i);
                    Tile underlying = gameMap.getTile((int)p.x, (int)p.y);

                    String texName;
                    boolean isNS = false;

                    if (i > 0 && preview.get(i - 1).x == p.x) isNS = true;
                    if (i < preview.size() - 1 && preview.get(i + 1).x == p.x) isNS = true;

                    if (underlying instanceof WaterTile) {
                        texName = isNS ? "bridge_ns" : "bridge_we";
                    } else {
                        texName = isNS ? "road_straight_ns" : "road_straight_we";
                    }

                    Texture shadowTex = get(texName);
                    if (shadowTex != null) {
                        Vector2 screenPos = gridToIso(p.x, p.y);
                        batch.draw(shadowTex, screenPos.x, screenPos.y);
                    }
                }
                batch.setColor(1f, 1f, 1f, 1f);
            }
        }

        // 3. Draw the Vehicles
        if (model.getVehiclesView() != null) {
            for (Vehicle v : model.getVehiclesView()) {
                Vector2 groundPos = getVehicleGroundScreenPosition(v);
                String texName = getVehicleTextureName(v);
                Texture vehicleTex = get(texName);

                if (vehicleTex != null) {
                    float centerX = groundPos.x - (vehicleTex.getWidth() / 2f);
                    float centerY = groundPos.y
                        - (vehicleTex.getHeight() * VEHICLE_SPRITE_GROUND_FACTOR_Y)
                        + VEHICLE_SPRITE_GROUND_OFFSET_Y_PIXELS;
                    batch.draw(vehicleTex, centerX, centerY);
                }
            }
        }

        batch.end();

        // --- HOVER OUTLINE ---
        if (inputHandler != null && inputHandler.getHoveredTile() != null) {
            Vector2 h = inputHandler.getHoveredTile();
            Vector2 origin = gridToIso(h.x, h.y);

            float hw = IsoMath.TILE_WIDTH / 2f;
            float hh = IsoMath.TILE_HEIGHT / 2f;

            float cx = origin.x + IsoMath.TILE_WIDTH / 2f;
            float cy = origin.y + hh; // Elevates the outline by 33 pixels to sit on the surface


            shapeRenderer.setProjectionMatrix(camera.combined);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            shapeRenderer.setColor(0f, 0f, 0f, 1f);
            // Diamond: bottom -> right -> top -> left -> bottom
            shapeRenderer.line(cx,      cy,      cx + hw, cy + hh);
            shapeRenderer.line(cx + hw, cy + hh, cx,      cy + hh * 2);
            shapeRenderer.line(cx,      cy + hh * 2, cx - hw, cy + hh);
            shapeRenderer.line(cx - hw, cy + hh, cx,      cy);
            shapeRenderer.end();
        }
    }

    private void initStopSourceBounds() {
        Texture stopTexture = get("stop");
        if (stopTexture == null) return;

        stopSrcX = 0;
        stopSrcY = 0;
        stopSrcWidth = stopTexture.getWidth();
        stopSrcHeight = stopTexture.getHeight();

        FileHandle fh = Gdx.files.internal("buildings/stop.png");
        if (!fh.exists()) return;

        Pixmap pixmap = null;
        try {
            pixmap = new Pixmap(fh);
            int minX = pixmap.getWidth();
            int minY = pixmap.getHeight();
            int maxX = -1;
            int maxY = -1;

            for (int y = 0; y < pixmap.getHeight(); y++) {
                for (int x = 0; x < pixmap.getWidth(); x++) {
                    int pixel = pixmap.getPixel(x, y);
                    int alpha = pixel & 0xff;
                    if (alpha > STOP_ALPHA_THRESHOLD) {
                        if (x < minX) minX = x;
                        if (y < minY) minY = y;
                        if (x > maxX) maxX = x;
                        if (y > maxY) maxY = y;
                    }
                }
            }

            if (maxX >= minX && maxY >= minY) {
                stopSrcX = minX;
                stopSrcY = minY;
                stopSrcWidth = maxX - minX + 1;
                stopSrcHeight = maxY - minY + 1;
            }
        } finally {
            if (pixmap != null) pixmap.dispose();
        }
    }

    private enum StopSide { EAST, WEST, NORTH, SOUTH }

    private void drawStop(Stop stop, Texture stopTexture, elte.games.model.core.map.Map gameMap) {
        float drawWidth = TILE_WIDTH * STOP_WIDTH_TILE_SCALE;
        float textureAspect = (float) stopSrcHeight / (float) stopSrcWidth;
        float drawHeight = drawWidth * textureAspect;

        StopSide side = chooseStopSide(stop, gameMap);
        Vector2 tilePos = gridToIso(stop.getGridX(), stop.getGridY());
        float groundX = tilePos.x + (TILE_WIDTH * STOP_GROUND_BASE_X);
        float groundY = tilePos.y + (TILE_HEIGHT * STOP_GROUND_BASE_Y);
        boolean flipX = false;

        if (side == StopSide.EAST) {
            groundX += TILE_WIDTH * STOP_SIDE_OFFSET_X;
        } else if (side == StopSide.WEST) {
            groundX -= TILE_WIDTH * STOP_SIDE_OFFSET_X;
            flipX = true;
        } else if (side == StopSide.NORTH) {
            groundY += TILE_HEIGHT * STOP_SIDE_OFFSET_Y;
            flipX = true;
        } else if (side == StopSide.SOUTH) {
            groundY -= TILE_HEIGHT * STOP_SIDE_OFFSET_Y;
        }

        float drawX = groundX - (drawWidth / 2f);
        float drawY = groundY - (drawHeight * STOP_FOOT_FROM_BOTTOM) + STOP_GROUND_LIFT_PIXELS;
        batch.draw(stopTexture, drawX, drawY, drawWidth, drawHeight,
            stopSrcX, stopSrcY, stopSrcWidth, stopSrcHeight, flipX, false);
    }

    private StopSide chooseStopSide(Stop stop, elte.games.model.core.map.Map gameMap) {
        int x = stop.getGridX();
        int y = stop.getGridY();

        int zoneDx = 0;
        int zoneDy = 0;
        Tile north = gameMap.getTile(x, y - 1);
        Tile south = gameMap.getTile(x, y + 1);
        Tile east = gameMap.getTile(x + 1, y);
        Tile west = gameMap.getTile(x - 1, y);

        if (isZoneTile(east)) zoneDx = 1;
        else if (isZoneTile(west)) zoneDx = -1;
        if (isZoneTile(south)) zoneDy = 1;
        else if (isZoneTile(north)) zoneDy = -1;

        Tile tile = gameMap.getTile(x, y);
        if (!(tile instanceof RoadTile)) {
            if (zoneDx > 0) return StopSide.EAST;
            if (zoneDx < 0) return StopSide.WEST;
            if (zoneDy > 0) return StopSide.SOUTH;
            if (zoneDy < 0) return StopSide.NORTH;
            return StopSide.EAST;
        }

        Set<Direction> connections = ((RoadTile) tile).getConnections();
        int nsScore = 0;
        int ewScore = 0;
        if (connections.contains(Direction.NORTH)) nsScore++;
        if (connections.contains(Direction.SOUTH)) nsScore++;
        if (connections.contains(Direction.EAST)) ewScore++;
        if (connections.contains(Direction.WEST)) ewScore++;

        if (nsScore > ewScore) {
            if (zoneDx > 0) return StopSide.EAST;
            if (zoneDx < 0) return StopSide.WEST;
            return ((x + y) & 1) == 0 ? StopSide.EAST : StopSide.WEST;
        }

        if (ewScore > nsScore) {
            if (zoneDy > 0) return StopSide.SOUTH;
            if (zoneDy < 0) return StopSide.NORTH;
            return ((x + y) & 1) == 0 ? StopSide.SOUTH : StopSide.NORTH;
        }

        if (Math.abs(zoneDx) >= Math.abs(zoneDy) && zoneDx != 0) {
            return zoneDx > 0 ? StopSide.EAST : StopSide.WEST;
        }
        if (zoneDy != 0) {
            return zoneDy > 0 ? StopSide.SOUTH : StopSide.NORTH;
        }
        return ((x + y) & 1) == 0 ? StopSide.EAST : StopSide.WEST;
    }

    private boolean isZoneTile(Tile tile) {
        return tile instanceof CityTile || tile instanceof FacilityTile;
    }

    private Map<Long, Stop> buildStopLookup(java.util.List<Stop> stops) {
        Map<Long, Stop> lookup = new HashMap<>();
        if (stops == null || stops.isEmpty()) return lookup;
        for (Stop stop : stops) {
            lookup.put(toTileKey(stop.getGridX(), stop.getGridY()), stop);
        }
        return lookup;
    }

    private long toTileKey(int x, int y) {
        return (((long) x) << 32) ^ (y & 0xffffffffL);
    }

    private Texture pickTexture(Tile tile, int x, int y, Tile[][] tiles, int w, int h) {
        if (tile instanceof RoadTile) return determineRoadTexture((RoadTile) tile);
        if (tile instanceof WaterTile) return get("water");
        if (tile instanceof ForestTile) {
            int count = ((ForestTile) tile).getTreeCount();
            if (count == 0) return get("dirt");
            Texture forestTex = get("forest_" + count + "_trees");
            return (forestTex != null) ? forestTex : get("forest_1_trees");
        }
        if (tile instanceof CityTile) return pickCityTexture((CityTile) tile, x, y);
        if (tile instanceof FacilityTile) return pickFacilityTexture((FacilityTile) tile, x, y);

        return get("grass");
    }

    // --- REFACTORED BRIDGE RENDERING ---
    private void drawBridgeTile(BridgeTile bridge, Vector2 tilePos) {
        BridgeType bridgeType = bridge.getBridgeType();
        String direction = getBridgeOrientationSuffix(bridge);

        if (bridgeType == BridgeType.WOODEN) {
            drawWoodenBridgeTile(direction, tilePos);
        } else if (bridgeType == BridgeType.METAL) {
            drawMetalBridgeTile(direction, tilePos);
        } else {
            // Concrete is our base standard bridge
            drawConcreteBridgeTile(direction, tilePos);
        }
    }

    private void drawConcreteBridgeTile(String direction, Vector2 tilePos) {
        Texture texture = get("bridge_" + direction);
        if (texture != null) {
            batch.draw(texture, tilePos.x, tilePos.y, CONCRETE_BRIDGE_RENDER_WIDTH, CONCRETE_BRIDGE_RENDER_HEIGHT);
        }
    }

    private void drawMetalBridgeTile(String direction, Vector2 tilePos) {
        Texture texture = get("metalBridge_" + direction);
        if (texture == null) {
            // Safe fallback if the asset is missing
            drawConcreteBridgeTile(direction, tilePos);
            return;
        }

        // We use the exact same cropping coordinates as the wooden bridge
        // to slice off the green grass blocks and dirt shores!
        if ("ns".equals(direction)) {
            drawBridgeCrop(texture, tilePos,
                WOOD_BRIDGE_NS_SRC_X, WOOD_BRIDGE_NS_SRC_Y,
                WOOD_BRIDGE_SRC_WIDTH, WOOD_BRIDGE_SRC_HEIGHT);
        } else {
            drawBridgeCrop(texture, tilePos,
                WOOD_BRIDGE_WE_SRC_X, WOOD_BRIDGE_WE_SRC_Y,
                WOOD_BRIDGE_SRC_WIDTH, WOOD_BRIDGE_SRC_HEIGHT);
        }
    }

    private void drawWoodenBridgeTile(String direction, Vector2 tilePos) {
        Texture texture = get("woodBridge_" + direction);
        if (texture == null) {
            drawConcreteBridgeTile(direction, tilePos);
            return;
        }

        if ("ns".equals(direction)) {
            drawBridgeCrop(texture, tilePos, WOOD_BRIDGE_NS_SRC_X, WOOD_BRIDGE_NS_SRC_Y, WOOD_BRIDGE_SRC_WIDTH, WOOD_BRIDGE_SRC_HEIGHT);
            return;
        }

        drawBridgeCrop(texture, tilePos, WOOD_BRIDGE_WE_SRC_X, WOOD_BRIDGE_WE_SRC_Y, WOOD_BRIDGE_SRC_WIDTH, WOOD_BRIDGE_SRC_HEIGHT);
    }

    private void drawBridgeCrop(Texture texture, Vector2 tilePos, int srcX, int srcY, int srcWidth, int srcHeight) {
        batch.draw(texture, tilePos.x, tilePos.y, CONCRETE_BRIDGE_RENDER_WIDTH, CONCRETE_BRIDGE_RENDER_HEIGHT,
            srcX, srcY, srcWidth, srcHeight, false, false);
    }

    private String getBridgeOrientationSuffix(BridgeTile bridge) {
        Set<Direction> conns = bridge.getConnections();
        if (conns.contains(Direction.NORTH) || conns.contains(Direction.SOUTH)) return "ns";
        if (conns.contains(Direction.EAST) || conns.contains(Direction.WEST)) return "we";
        return bridge.isHorizontal() ? "we" : "ns";
    }
    // ------------------------------------

    private Texture pickCityTexture(CityTile ct, int x, int y) {
        java.util.List<Tile> cityTiles = ct.getCity().getTiles();
        if (cityTiles.isEmpty()) return get("sand");

        // Get the city's unique ID to use as a "seed" for randomness
        int cityId = ct.getCity().getId();

        // Create a pseudo-random number based on the tile's coordinates and the city ID.
        // This ensures the city looks mixed up, but doesn't flicker every frame!
        int randomSeed = (x * 7 + y * 13 + cityId);

        // We will randomly pick between building1, building2, building3, and building4
        int buildingIndex = (randomSeed % 4) + 1;
        Texture bld = get("building" + buildingIndex);

        // If the texture exists, draw a building. If not, fallback to concrete/sand.
        return (bld != null) ? bld : get("sand");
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
                case FARM: return get("farm");
                case IRON_MINE:  return get("iron_mine");
                default:            return get("building4");
            }
        }
        // 2. Draw the surrounding ground for the rest of the 2x2 area!
        if (ft.getFacility().getType() == elte.games.enums.FacilityType.FARM) {
            Texture farmland = get("farmland");
            return (farmland != null) ? farmland : get("grass");

        } else if (ft.getFacility().getType() == elte.games.enums.FacilityType.IRON_MINE) {
            Texture mineField = get("mine_field");
            return (mineField != null) ? mineField : get("dirt"); // Fallback to dirt just in case

        } else {
            return get("dirt"); // Paper, Steel, and Wood factories get normal dirt
        }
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
            else if (conns.contains(Direction.EAST) && conns.contains(Direction.NORTH)) textureName = "road_curve_nw";
            else if (conns.contains(Direction.NORTH) && conns.contains(Direction.WEST)) textureName = "road_curve_sw";
            else if (conns.contains(Direction.WEST) && conns.contains(Direction.SOUTH)) textureName = "road_curve_se";
            else if (conns.contains(Direction.SOUTH) && conns.contains(Direction.EAST)) textureName = "road_curve_ne";
        } else if (count == 3) {
            if (!conns.contains(Direction.SOUTH)) textureName = "road_t_swn";
            if (!conns.contains(Direction.WEST))  textureName = "road_t_nwe";
            if (!conns.contains(Direction.NORTH)) textureName = "road_t_sen";
            if (!conns.contains(Direction.EAST))  textureName = "road_t_swe";
        } else if (count == 4) {
            textureName = "road_4way";
        }
        return get(textureName);
    }

    private Vector2 getVehicleGroundScreenPosition(Vehicle v) {
        Vector2 renderGridPosition = v.getRenderGridPosition();
        Vector2 tileOrigin = gridToIso(renderGridPosition.x, renderGridPosition.y);
        return new Vector2(
            tileOrigin.x + VEHICLE_ROAD_CENTER_SCREEN_X,
            tileOrigin.y + VEHICLE_ROAD_CENTER_SCREEN_Y
        );
    }

    private String getVehicleTextureName(Vehicle v) {
        String direction = getVehicleDirectionSuffix(v);
        String vehicleTextureName = getVehicleTypeKey(v) + "_" + direction;
        if (get(vehicleTextureName) != null) {
            return vehicleTextureName;
        }

        String levelFallbackTextureName = getVehicleLevelFallbackTextureName(v, direction);
        if (levelFallbackTextureName != null) {
            return levelFallbackTextureName;
        }

        String fallbackTextureName = FALLBACK_VEHICLE_TEXTURE_BASE + "_" + direction;
        if (get(fallbackTextureName) != null) {
            return fallbackTextureName;
        }

        return FALLBACK_VEHICLE_TEXTURE_BASE + "_ne";
    }

    private String getVehicleTypeKey(Vehicle v) {
        boolean level2 = Vehicle.LEVEL_2.equals(v.getVehicleLevel());
        if (v instanceof Van) return level2 ? VAN_LEVEL_2_TEXTURE_BASE : VAN_TEXTURE_BASE;
        if (v instanceof Bus) return level2 ? BUS_LEVEL_2_TEXTURE_BASE : BUS_TEXTURE_BASE;
        if (v instanceof Truck) return level2 ? TRUCK_LEVEL_2_TEXTURE_BASE : TRUCK_TEXTURE_BASE;
        return FALLBACK_VEHICLE_TEXTURE_BASE;
    }

    private String getVehicleLevelFallbackTextureName(Vehicle v, String direction) {
        if (v instanceof Truck && Vehicle.LEVEL_2.equals(v.getVehicleLevel()) && "e".equals(direction)
            && get("truckBlue1_e") != null) {
            return "truckBlue1_e";
        }
        return null;
    }

    private String getVehicleDirectionSuffix(Vehicle v) {
        Vector2 motionGrid = v.getRenderTangent();
        float motionGridX = motionGrid.x;
        float motionGridY = motionGrid.y;

        if (motionGrid.isZero(0.0001f)) {
            Direction dir = v.getCurrentHeading();
            if (dir == Direction.EAST) motionGridX = 1f;
            else if (dir == Direction.WEST) motionGridX = -1f;
            else if (dir == Direction.NORTH) motionGridY = 1f;
            else if (dir == Direction.SOUTH) motionGridY = -1f;
        }

        float motionScreenX = (motionGridX - motionGridY) * (TILE_WIDTH / 2f);
        float motionScreenY = (motionGridX + motionGridY) * (TILE_HEIGHT / 2f);

        if (motionScreenX >= 0f && motionScreenY >= 0f) return "ne";
        if (motionScreenX < 0f && motionScreenY >= 0f) return "nw";
        if (motionScreenX >= 0f && motionScreenY < 0f) return "se";
        return "sw";
    }

    private Texture get(String key) {
        return textures.getOrDefault(key, null);
    }

    public Vector2 gridToIso(float gridX, float gridY) {
        return IsoMath.gridToIso(gridX, gridY);
    }

    public Vector2 isoToGrid(float screenX, float screenY) {
        Vector3 worldCoords = viewport.unproject(new Vector3(screenX, screenY, 0));
        return IsoMath.worldToGridRoundedTileCenter(worldCoords.x, worldCoords.y);
    }

    private IsoMath.TileBounds getVisibleTileBounds(int mapWidth, int mapHeight) {
        int left = viewport.getScreenX();
        int top = viewport.getScreenY();
        int right = left + viewport.getScreenWidth();
        int bottom = top + viewport.getScreenHeight();

        Vector2 bottomLeft = toWorldCorner(left, bottom);
        Vector2 bottomRight = toWorldCorner(right, bottom);
        Vector2 topLeft = toWorldCorner(left, top);
        Vector2 topRight = toWorldCorner(right, top);

        return IsoMath.visibleTileBounds(
            bottomLeft,
            bottomRight,
            topLeft,
            topRight,
            mapWidth,
            mapHeight,
            VISIBLE_TILE_MARGIN
        );
    }

    private Vector2 toWorldCorner(int screenX, int screenY) {
        Vector3 worldCoords = viewport.unproject(new Vector3(screenX, screenY, 0));
        return new Vector2(worldCoords.x, worldCoords.y);
    }

    public void resize(int width, int height) {
        viewport.update(width, height, false);
        camera.position.set(640, 2240, 0);
        camera.zoom = 2.5f;
        camera.update();
    }

    public OrthographicCamera getCamera() { return camera; }
    public Viewport getViewport() { return viewport; }
    public SpriteBatch getBatch()         { return batch; }

    public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();
        for (Texture tex : textures.values()) tex.dispose();
    }
}
