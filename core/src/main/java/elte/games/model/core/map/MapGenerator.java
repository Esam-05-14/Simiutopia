package elte.games.model.core.map;

import elte.games.model.core.enums.*;

import java.util.*;

/**
 * MapGenerator — procedural map generation pipeline:
 *
 *  Step 1 — Elevation noise   → land vs water
 *  Step 2 — CA smoothing      → proper lakes from noisy specks
 *  Step 3 — River carving     → connects lakes with winding rivers
 *  Step 4 — Moisture noise    → small scattered forest patches on grass
 *  Step 5 — Place cities and facilities
 *  Step 5b— Forest buffer     → clear forest within 6 tiles of any zone
 *  Step 6 — Road network      → Prim's MST + A* per connection
 */
public class MapGenerator {

    // ── Terrain ───────────────────────────────────────────────────────────────
    private static final float WATER_THRESHOLD  = 0.38f;
    private static final float NOISE_FREQUENCY  = 0.045f;

    // ── Forest ────────────────────────────────────────────────────────────────
    private static final float FOREST_THRESHOLD       = 0.72f;  // high = less forest
    private static final float FOREST_NOISE_FREQUENCY = 0.10f;  // high = smaller patches
    private static final int   FOREST_CITY_BUFFER     = 6;      // clear forest near zones

    // ── Water smoothing ───────────────────────────────────────────────────────
    private static final int CA_PASSES = 3;

    // ── Rivers ────────────────────────────────────────────────────────────────
    private static final int RIVER_COUNT   = 3;
    private static final int RIVER_MIN_LEN = 15;
    private static final int RIVER_MAX_LEN = 35;

    // ── Zones ─────────────────────────────────────────────────────────────────
    private static final int NUM_CITIES       = 4;
    private static final int NUM_FACILITIES   = 6;
    private static final int CITY_SIZE        = 3;
    private static final int FACILITY_SIZE    = 2;
    private static final int CITY_SPACING     = 12;
    private static final int FACILITY_SPACING = 7;

    private static final String[] CITY_NAMES = {
        "Oakvale", "Ironhold", "Riverside", "Meadowbrook", "Stonebridge", "Harborton"
    };

    private static final FacilityType[] FAC_TYPES = {
        FacilityType.FARM, FacilityType.PAPER_FACTORY,
        FacilityType.IRON_MINE,  FacilityType.STEEL_FACTORY,
        FacilityType.FARM, FacilityType.WOOD_FACTORY
    };
    private static final CargoType[] FAC_OUTPUTS = {
        CargoType.TIN_PAPER,        CargoType.PROCESSED_PAPER,
        CargoType.IRON,             CargoType.STEEL,
        CargoType.WOOD,            CargoType.FURNITURE
    };
    private static final String[] FAC_NAMES = {
        "Paper Crop Farm",  "Paper Plant A",
        "Iron Mine A",      "Steel Mill A",
        "Lumber Camp A",    "Furniture Factory A"
    };

    // ── Fields ────────────────────────────────────────────────────────────────
    private long   seed;
    private String algorithm;
    private Random random;

    public MapGenerator(long seed, String algorithm) {
        this.seed      = seed;
        this.algorithm = algorithm;
        this.random    = new Random(seed);
    }

    // =========================================================================
    //  PUBLIC ENTRY POINT
    // =========================================================================
    public Map generate(int width, int height) {
        random = new Random(seed);

        OpenSimplexNoise elevationNoise = new OpenSimplexNoise(seed);
        OpenSimplexNoise moistureNoise  = new OpenSimplexNoise(seed + 99991L);

        // tiles[y][x] — row-major to match Map.getTile(x, y)
        Tile[][] tiles = new Tile[height][width];

        // Step 1: elevation → land vs water
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                double raw = elevationNoise.eval(x * NOISE_FREQUENCY, y * NOISE_FREQUENCY);
                float  h   = (float)(raw + 1.0) / 2.0f;

                // --- THE COASTAL RING FIX ---
                float nx   = (float) x / width  * 2 - 1;
                float ny   = (float) y / height * 2 - 1;
                float edge = Math.max(Math.abs(nx), Math.abs(ny));

                if (edge > 0.40f && edge <= 0.55f) {
                    h += 0.25f;
                }

                h *= islandFade(x, y, width, height);

                if (h < WATER_THRESHOLD) {
                    tiles[y][x] = new WaterTile(x, y, h < WATER_THRESHOLD * 0.4f);
                } else {
                    tiles[y][x] = new GrassTile(x, y);
                }
            }
        }

        // Step 2: smooth water into proper lakes
        tiles = smoothWater(tiles, width, height);

        // Step 3: carve rivers
        carveRivers(tiles, width, height);

        // Step 4: forests — small scattered patches on grass only
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (!(tiles[y][x] instanceof GrassTile)) continue;
                double raw      = moistureNoise.eval(x * FOREST_NOISE_FREQUENCY,
                    y * FOREST_NOISE_FREQUENCY);
                float  moisture = (float)(raw + 1.0) / 2.0f;
                if (moisture > FOREST_THRESHOLD) {
                    ForestTile ft = new ForestTile(x, y);
                    int trees = 1 + (int)((moisture - FOREST_THRESHOLD)
                        / (1.0f - FOREST_THRESHOLD) * 3.99f);
                    ft.setTreeCount(Math.min(trees, 4));
                    tiles[y][x] = ft;
                }
            }
        }

        // Step 5: place cities and facilities
        List<City>     cities     = placeCities(tiles, width, height);
        List<Facility> facilities = placeFacilities(tiles, width, height, cities);

        // Step 5b: clear forest near every zone
        clearForestBuffer(tiles, width, height, cities, facilities);

        // Step 6: road network
        buildRoadNetwork(tiles, width, height, cities, facilities);

        Map map = new Map();
        map.setWidth(width);
        map.setHeight(height);
        map.setTiles(tiles);
        map.setCities(cities);
        map.setFacilities(facilities);
        map.setStops(new ArrayList<>());
        map.setRoads(new ArrayList<>());
        map.updateAllRoadConnections();
        return map;
    }

    // =========================================================================
    //  STEP 2 — CA WATER SMOOTHING
    // =========================================================================
    private Tile[][] smoothWater(Tile[][] tiles, int width, int height) {
        for (int pass = 0; pass < CA_PASSES; pass++) {
            Tile[][] next = new Tile[height][width];
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int wn = countWaterNeighbours(tiles, x, y, width, height);
                    next[y][x] = (wn >= 5)
                        ? new WaterTile(x, y, wn >= 7)
                        : new GrassTile(x, y);
                }
            }
            tiles = next;
        }
        return tiles;
    }

    private int countWaterNeighbours(Tile[][] tiles, int cx, int cy, int w, int h) {
        int count = 0;
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if (dx == 0 && dy == 0) continue;
                int nx = cx + dx, ny = cy + dy;
                if (nx < 0 || nx >= w || ny < 0 || ny >= h) count++;
                else if (tiles[ny][nx] instanceof WaterTile)  count++;
            }
        }
        return count;
    }

    // =========================================================================
    //  STEP 3 — RIVER CARVING
    // =========================================================================
    private void carveRivers(Tile[][] tiles, int width, int height) {
        int[] dx = {0, 1, 0, -1};
        int[] dy = {-1, 0, 1, 0};

        for (int r = 0; r < RIVER_COUNT; r++) {
            int sx = -1, sy = -1;
            for (int attempt = 0; attempt < 300; attempt++) {
                int tx = random.nextInt(width), ty = random.nextInt(height);
                if (tiles[ty][tx] instanceof WaterTile) { sx = tx; sy = ty; break; }
            }
            if (sx == -1) continue;

            int x = sx, y = sy;
            int dir = random.nextInt(4);
            int len = RIVER_MIN_LEN + random.nextInt(RIVER_MAX_LEN - RIVER_MIN_LEN + 1);

            for (int step = 0; step < len; step++) {
                if (random.nextFloat() > 0.70f) dir = (dir + 1 + random.nextInt(3)) % 4;
                int nx = x + dx[dir], ny = y + dy[dir];
                if (nx > 0 && nx < width - 1 && ny > 0 && ny < height - 1) {
                    tiles[ny][nx] = new WaterTile(nx, ny, false);
                    x = nx; y = ny;
                }
            }
        }
    }

    // =========================================================================
    //  STEP 5a — CITY PLACEMENT
    // =========================================================================
    private List<City> placeCities(Tile[][] tiles, int width, int height) {
        List<City>  cities        = new ArrayList<>();
        List<int[]> placedCorners = new ArrayList<>();
        int id = 1;

        int cityMinX = (int)(width  * 0.20f);
        int cityMinY = (int)(height * 0.20f);
        int cityMaxX = (int)(width  * 0.80f) - CITY_SIZE;
        int cityMaxY = (int)(height * 0.80f) - CITY_SIZE;

        for (int attempt = 0; attempt < 2000 && cities.size() < NUM_CITIES; attempt++) {
            int cx = cityMinX + random.nextInt(Math.max(1, cityMaxX - cityMinX));
            int cy = cityMinY + random.nextInt(Math.max(1, cityMaxY - cityMinY));
            if (!blockIsAllGrass(tiles, cx, cy, CITY_SIZE))    continue;
            if (tooClose(cx, cy, placedCorners, CITY_SPACING)) continue;

            String name = (id - 1 < CITY_NAMES.length) ? CITY_NAMES[id - 1] : "City " + id;
            List<Tile> cityTiles = new ArrayList<>();
            City city = new City(id++, name, cityTiles);
            city.setPopulation(1000 + random.nextInt(9000));

            for (int dy = 0; dy < CITY_SIZE; dy++) {
                for (int ddx = 0; ddx < CITY_SIZE; ddx++) {
                    CityTile ct = new CityTile(cx + ddx, cy + dy, city);
                    tiles[cy + dy][cx + ddx] = ct;
                    cityTiles.add(ct);
                }
            }
            cities.add(city);
            placedCorners.add(new int[]{cx, cy});
        }
        return cities;
    }

    // =========================================================================
    //  STEP 5b — FACILITY PLACEMENT
    // =========================================================================
//    private List<Facility> placeFacilities(Tile[][] tiles, int width, int height,
//                                           List<City> cities) {
//        List<Facility> facilities    = new ArrayList<>();
//        List<int[]>    placedCorners = new ArrayList<>();
//
//        for (City c : cities) {
//            if (!c.getTiles().isEmpty()) {
//                Tile t = c.getTiles().get(0);
//                placedCorners.add(new int[]{t.getGridX(), t.getGridY()});
//            }
//        }
//
//        int id = 1, typeIndex = 0;
//
//        int facMinX = (int)(width  * 0.15f);
//        int facMinY = (int)(height * 0.15f);
//        int facMaxX = (int)(width  * 0.85f) - FACILITY_SIZE;
//        int facMaxY = (int)(height * 0.85f) - FACILITY_SIZE;
//
//        for (int attempt = 0; attempt < 3000 && facilities.size() < NUM_FACILITIES; attempt++) {
//            int fx = facMinX + random.nextInt(Math.max(1, facMaxX - facMinX));
//            int fy = facMinY + random.nextInt(Math.max(1, facMaxY - facMinY));
//            if (!blockIsAllGrass(tiles, fx, fy, FACILITY_SIZE))    continue;
//            if (tooClose(fx, fy, placedCorners, FACILITY_SPACING)) continue;
//
//            int          ti = typeIndex % FAC_TYPES.length;
//            FacilityType ft = FAC_TYPES[ti];
//            CargoType    coIn = null;
//            CargoType    coOut = FAC_OUTPUTS[ti];
//            String       fn = FAC_NAMES[ti];
//            if (ft == FacilityType.PAPER_FACTORY) coIn = CargoType.TIN_PAPER;
//            else if (ft == FacilityType.STEEL_FACTORY) coIn = CargoType.IRON;
//            else if (ft == FacilityType.WOOD_FACTORY) coIn = CargoType.WOOD;
//            typeIndex++;
//
//            List<Tile> facTiles = new ArrayList<>();
//            Facility fac = new Facility(id++, fn, facTiles, ft, coIn, coOut, 50,50,  1.0f);
//
//            for (int dy = 0; dy < FACILITY_SIZE; dy++) {
//                for (int ddx = 0; ddx < FACILITY_SIZE; ddx++) {
//                    FacilityTile fft = new FacilityTile(fx + ddx, fy + dy, fac);
//                    tiles[fy + dy][fx + ddx] = fft;
//                    facTiles.add(fft);
//                }
//            }
//            facilities.add(fac);
//            placedCorners.add(new int[]{fx, fy});
//        }
//        return facilities;
//    }
    private List<Facility> placeFacilities(Tile[][] tiles, int width, int height, List<City> cities) {
        List<Facility> facilities    = new ArrayList<>();
        List<int[]>    placedCorners = new ArrayList<>();

        // Keep track of cities to avoid bulldozing them
        for (City c : cities) {
            if (!c.getTiles().isEmpty()) {
                Tile t = c.getTiles().get(0);
                placedCorners.add(new int[]{t.getGridX(), t.getGridY()});
            }
        }

        int id = 1;
        int facMinX = (int)(width  * 0.15f);
        int facMinY = (int)(height * 0.15f);
        int facMaxX = (int)(width  * 0.85f) - FACILITY_SIZE;
        int facMaxY = (int)(height * 0.85f) - FACILITY_SIZE;

        // --- NEW LOGIC: We loop by 2! We spawn the Raw Producer and its Factory as a pair. ---
        for (int typeIndex = 0; typeIndex < NUM_FACILITIES && typeIndex < FAC_TYPES.length; typeIndex += 2) {

            // ==========================================
            // 1. PLACE RAW MATERIAL PRODUCER (Farms/Mines)
            // ==========================================
            int rawX = -1, rawY = -1;
            for (int attempt = 0; attempt < 3000; attempt++) {
                int fx = facMinX + random.nextInt(Math.max(1, facMaxX - facMinX));
                int fy = facMinY + random.nextInt(Math.max(1, facMaxY - facMinY));

                if (!blockIsAllGrass(tiles, fx, fy, FACILITY_SIZE)) continue;
                if (tooClose(fx, fy, placedCorners, FACILITY_SPACING)) continue;

                rawX = fx; rawY = fy;
                break;
            }

            // If we successfully found a spot, build it!
            if (rawX != -1) {
                FacilityType ft = FAC_TYPES[typeIndex];
                CargoType    coOut = FAC_OUTPUTS[typeIndex];
                String       fn = FAC_NAMES[typeIndex];

                List<Tile> facTiles = new ArrayList<>();
                Facility fac = new Facility(id++, fn, facTiles, ft, null, coOut, 50, 50, 1.0f);

                for (int dy = 0; dy < FACILITY_SIZE; dy++) {
                    for (int ddx = 0; ddx < FACILITY_SIZE; ddx++) {
                        FacilityTile fft = new FacilityTile(rawX + ddx, rawY + dy, fac);
                        tiles[rawY + dy][rawX + ddx] = fft;
                        facTiles.add(fft);
                    }
                }
                facilities.add(fac);
                placedCorners.add(new int[]{rawX, rawY});
            }

            // ==========================================
            // 2. PLACE MATCHING FACTORY NEARBY!
            // ==========================================
            if (rawX != -1 && (typeIndex + 1) < FAC_TYPES.length) {
                int factX = -1, factY = -1;

                // Try to place it 10 to 25 tiles away from the raw material to create an "Industrial Zone"
                for (int attempt = 0; attempt < 3000; attempt++) {
                    int offsetX = (random.nextBoolean() ? 1 : -1) * (10 + random.nextInt(15));
                    int offsetY = (random.nextBoolean() ? 1 : -1) * (10 + random.nextInt(15));

                    int fx = Math.max(facMinX, Math.min(facMaxX, rawX + offsetX));
                    int fy = Math.max(facMinY, Math.min(facMaxY, rawY + offsetY));

                    if (!blockIsAllGrass(tiles, fx, fy, FACILITY_SIZE)) continue;
                    if (tooClose(fx, fy, placedCorners, FACILITY_SPACING)) continue;

                    factX = fx; factY = fy;
                    break;
                }

                // Fallback: If the area around the farm/mine is covered in water, just put it anywhere valid
                if (factX == -1) {
                    for (int attempt = 0; attempt < 3000; attempt++) {
                        int fx = facMinX + random.nextInt(Math.max(1, facMaxX - facMinX));
                        int fy = facMinY + random.nextInt(Math.max(1, facMaxY - facMinY));
                        if (!blockIsAllGrass(tiles, fx, fy, FACILITY_SIZE)) continue;
                        if (tooClose(fx, fy, placedCorners, FACILITY_SPACING)) continue;
                        factX = fx; factY = fy;
                        break;
                    }
                }

                // If we successfully found a spot, build the factory!
                if (factX != -1) {
                    FacilityType ft = FAC_TYPES[typeIndex + 1];
                    CargoType    coOut = FAC_OUTPUTS[typeIndex + 1];
                    CargoType    coIn = null;
                    String       fn = FAC_NAMES[typeIndex + 1];

                    // Assign proper inputs
                    if (ft == FacilityType.PAPER_FACTORY) coIn = CargoType.TIN_PAPER;
                    else if (ft == FacilityType.STEEL_FACTORY) coIn = CargoType.IRON;
                    else if (ft == FacilityType.WOOD_FACTORY) coIn = CargoType.WOOD;

                    List<Tile> facTiles = new ArrayList<>();
                    Facility fac = new Facility(id++, fn, facTiles, ft, coIn, coOut, 50, 50, 1.0f);

                    for (int dy = 0; dy < FACILITY_SIZE; dy++) {
                        for (int ddx = 0; ddx < FACILITY_SIZE; ddx++) {
                            FacilityTile fft = new FacilityTile(factX + ddx, factY + dy, fac);
                            tiles[factY + dy][factX + ddx] = fft;
                            facTiles.add(fft);
                        }
                    }
                    facilities.add(fac);
                    placedCorners.add(new int[]{factX, factY});
                }
            }
        }
        return facilities;
    }
    // =========================================================================
    //  STEP 5c — FOREST BUFFER
    //  Wipe forest within FOREST_CITY_BUFFER tiles of any city or facility tile.
    // =========================================================================
    private void clearForestBuffer(Tile[][] tiles, int width, int height,
                                   List<City> cities, List<Facility> facilities) {
        List<int[]> zonePositions = new ArrayList<>();
        for (City c     : cities)     for (Tile t : c.getTiles()) zonePositions.add(new int[]{t.getGridX(), t.getGridY()});
        for (Facility f : facilities) for (Tile t : f.getTiles()) zonePositions.add(new int[]{t.getGridX(), t.getGridY()});

        for (int[] pos : zonePositions) {
            for (int dy = -FOREST_CITY_BUFFER; dy <= FOREST_CITY_BUFFER; dy++) {
                for (int dx = -FOREST_CITY_BUFFER; dx <= FOREST_CITY_BUFFER; dx++) {
                    int nx = pos[0] + dx, ny = pos[1] + dy;
                    if (nx < 0 || nx >= width || ny < 0 || ny >= height) continue;
                    if (tiles[ny][nx] instanceof ForestTile)
                        tiles[ny][nx] = new GrassTile(nx, ny);
                }
            }
        }
    }

    // =========================================================================
    //  STEP 6 — ROAD NETWORK  (Prim's MST + A*)
    // =========================================================================
    private void buildRoadNetwork(Tile[][] tiles, int width, int height,
                                  List<City> cities, List<Facility> facilities) {
        List<int[]> nodes = new ArrayList<>();
        for (City c     : cities)     addCentre(nodes, c.getTiles());
        for (Facility f : facilities) addCentre(nodes, f.getTiles());
        if (nodes.size() < 2) return;

        boolean[] inTree = new boolean[nodes.size()];
        inTree[0] = true;
        int inTreeCount = 1;

        while (inTreeCount < nodes.size()) {
            int bestA = -1, bestB = -1;
            float bestDist = Float.MAX_VALUE;
            for (int i = 0; i < nodes.size(); i++) {
                if (!inTree[i]) continue;
                for (int j = 0; j < nodes.size(); j++) {
                    if (inTree[j]) continue;
                    float d = dist(nodes.get(i), nodes.get(j));
                    if (d < bestDist) { bestDist = d; bestA = i; bestB = j; }
                }
            }
            if (bestB == -1) break;
            aStarRoad(tiles, width, height, nodes.get(bestA), nodes.get(bestB));
            inTree[bestB] = true;
            inTreeCount++;
        }
    }

    private void aStarRoad(Tile[][] tiles, int width, int height, int[] from, int[] to) {
        int ex = to[0], ey = to[1];
        float[][] g       = new float[height][width];
        int[][]   parentX = new int[height][width];
        int[][]   parentY = new int[height][width];
        boolean[] visited = new boolean[height * width];

        for (float[] row : g)      Arrays.fill(row, Float.MAX_VALUE);
        for (int[]   row : parentX) Arrays.fill(row, -1);

        g[from[1]][from[0]] = 0f;
        PriorityQueue<float[]> open = new PriorityQueue<>(
            Comparator.comparingDouble(a -> a[0]));
        open.add(new float[]{ manhattan(from[0], from[1], ex, ey), from[0], from[1] });

        int[] ddx = {0, 1, 0, -1};
        int[] ddy = {-1, 0, 1, 0};

        while (!open.isEmpty()) {
            float[] cur = open.poll();
            int cx = (int) cur[1], cy = (int) cur[2];
            int idx = cy * width + cx;
            if (visited[idx]) continue;
            visited[idx] = true;

            if (cx == ex && cy == ey) {
                int rx = cx, ry = cy;
                while (parentX[ry][rx] != -1) {
                    Tile t = tiles[ry][rx];
                    if (t instanceof GrassTile || t instanceof ForestTile)
                        tiles[ry][rx] = new RoadTile(rx, ry, 1.0f);
                    int npx = parentX[ry][rx], npy = parentY[ry][rx];
                    rx = npx; ry = npy;
                }
                return;
            }

            for (int d = 0; d < 4; d++) {
                int nx = cx + ddx[d], ny = cy + ddy[d];
                if (nx < 0 || nx >= width || ny < 0 || ny >= height) continue;
                if (visited[ny * width + nx]) continue;
                float newG = g[cy][cx] + moveCost(tiles, nx, ny, width, height);
                if (newG < g[ny][nx]) {
                    g[ny][nx]       = newG;
                    parentX[ny][nx] = cx;
                    parentY[ny][nx] = cy;
                    open.add(new float[]{ newG + manhattan(nx, ny, ex, ey), nx, ny });
                }
            }
        }
    }

    private float moveCost(Tile[][] tiles, int x, int y, int w, int h) {
        Tile t = tiles[y][x];

        if (t instanceof RoadTile) return 0.01f;

        if (t instanceof GrassTile || t instanceof ForestTile) {
            boolean nearRoad = false;
            if (x > 0 && tiles[y][x-1] instanceof RoadTile) nearRoad = true;
            if (x < w - 1 && tiles[y][x+1] instanceof RoadTile) nearRoad = true;
            if (y > 0 && tiles[y-1][x] instanceof RoadTile) nearRoad = true;
            if (y < h - 1 && tiles[y+1][x] instanceof RoadTile) nearRoad = true;

            float baseCost = (t instanceof GrassTile) ? 1.0f : 3.0f;
            if (nearRoad) return baseCost + 15.0f;

            return baseCost;
        }

        if (t instanceof WaterTile)  return 1000f;
        return 5000f; // city/facility — go around
    }

    // =========================================================================
    //  HELPERS
    // =========================================================================
    private float islandFade(int x, int y, int width, int height) {
        float nx   = (float) x / width  * 2 - 1;
        float ny   = (float) y / height * 2 - 1;
        float edge = Math.max(Math.abs(nx), Math.abs(ny));
        return 1.0f - Math.max(0f, edge - 0.55f) * 3.0f;
    }

    private void addCentre(List<int[]> nodes, List<Tile> zoneTiles) {
        if (zoneTiles == null || zoneTiles.isEmpty()) return;
        int sx = 0, sy = 0;
        for (Tile t : zoneTiles) { sx += t.getGridX(); sy += t.getGridY(); }
        nodes.add(new int[]{ sx / zoneTiles.size(), sy / zoneTiles.size() });
    }

    private boolean blockIsAllGrass(Tile[][] tiles, int cx, int cy, int size) {
        for (int dy = 0; dy < size; dy++)
            for (int dx = 0; dx < size; dx++)
                if (!(tiles[cy + dy][cx + dx] instanceof GrassTile)) return false;
        return true;
    }

    private boolean tooClose(int cx, int cy, List<int[]> corners, int spacing) {
        for (int[] c : corners)
            if (Math.abs(cx - c[0]) < spacing && Math.abs(cy - c[1]) < spacing) return true;
        return false;
    }

    private float manhattan(int x1, int y1, int x2, int y2) {
        return Math.abs(x1 - x2) + Math.abs(y1 - y2);
    }

    private float dist(int[] a, int[] b) {
        float dx = a[0] - b[0], dy = a[1] - b[1];
        return (float) Math.sqrt(dx * dx + dy * dy);
    }

    public void setSeed(long s)                { this.seed = s; this.random = new Random(s); }
    public long getSeed()                      { return seed; }
    public String getAlgorithm()               { return algorithm; }
    public void setAlgorithm(String algorithm) { this.algorithm = algorithm; }
}
