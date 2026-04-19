package elte.games.model.core.map;

import elte.games.model.core.enums.TileType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class MapGeneratorTest {

    private MapGenerator generator;

    // We use a fixed seed so every test run produces the exact same map.
    private static final long SEED = 12345L;
    private static final int WIDTH  = 80;
    private static final int HEIGHT = 60;

    @BeforeEach
    void setUp() {
        generator = new MapGenerator(SEED, "simplex");
    }

    // ── Basic output structure ────────────────────────────────────────────────

    @Test
    void generate_ReturnedMapHasCorrectDimensions() {
        Map map = generator.generate(WIDTH, HEIGHT);

        assertEquals(WIDTH,  map.getWidth(),  "Map width should match requested width");
        assertEquals(HEIGHT, map.getHeight(), "Map height should match requested height");
    }

    @Test
    void generate_TileArrayMatchesDimensions() {
        Map map = generator.generate(WIDTH, HEIGHT);
        Tile[][] tiles = map.getTiles();

        // tiles[y][x] — outer array is height, inner is width
        assertEquals(HEIGHT, tiles.length,    "Outer array (rows) should equal height");
        assertEquals(WIDTH,  tiles[0].length, "Inner array (cols) should equal width");
    }

    @Test
    void generate_NoNullTiles() {
        Map map = generator.generate(WIDTH, HEIGHT);
        Tile[][] tiles = map.getTiles();

        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                assertNotNull(tiles[y][x], "Tile at (" + x + "," + y + ") should not be null");
            }
        }
    }

    // ── Cities and Facilities ─────────────────────────────────────────────────

    @Test
    void generate_ProducesExpectedNumberOfCities() {
        Map map = generator.generate(WIDTH, HEIGHT);
        // The generator targets 4 cities. With a valid seed and large enough map it should hit that.
        int cityCount = map.getCities().size();
        assertTrue(cityCount >= 1 && cityCount <= 4,
            "Expected 1–4 cities, got " + cityCount);
    }

    @Test
    void generate_ProducesExpectedNumberOfFacilities() {
        Map map = generator.generate(WIDTH, HEIGHT);
        int facCount = map.getFacilities().size();
        assertTrue(facCount >= 1 && facCount <= 6,
            "Expected 1–6 facilities, got " + facCount);
    }

    @Test
    void generate_CityTilesAreRegisteredInCityObject() {
        Map map = generator.generate(WIDTH, HEIGHT);
        map.getCities().forEach(city -> {
            assertFalse(city.getTiles().isEmpty(),
                "City '" + city.getName() + "' should have tiles registered");
        });
    }

    @Test
    void generate_FacilityTilesAreRegisteredInFacilityObject() {
        Map map = generator.generate(WIDTH, HEIGHT);
        map.getFacilities().forEach(fac -> {
            assertFalse(fac.getTiles().isEmpty(),
                "Facility '" + fac.getName() + "' should have tiles registered");
        });
    }

    @Test
    void generate_CityTilesOnMapMatchCityObject() {
        // The CityTile on the grid should reference back to the same City object.
        Map map = generator.generate(WIDTH, HEIGHT);
        map.getCities().forEach(city -> {
            city.getTiles().forEach(t -> {
                assertTrue(t instanceof CityTile,
                    "All tiles in a City's list should be CityTiles");
                assertEquals(city, ((CityTile) t).getCity(),
                    "CityTile should reference its parent City");
            });
        });
    }

    @Test
    void generate_FacilityTilesOnMapMatchFacilityObject() {
        Map map = generator.generate(WIDTH, HEIGHT);
        map.getFacilities().forEach(fac -> {
            fac.getTiles().forEach(t -> {
                assertTrue(t instanceof FacilityTile,
                    "All tiles in a Facility's list should be FacilityTiles");
                assertEquals(fac, ((FacilityTile) t).getFacility(),
                    "FacilityTile should reference its parent Facility");
            });
        });
    }

    // ── Terrain content ───────────────────────────────────────────────────────

    @Test
    void generate_ContainsAtLeastSomeWaterTiles() {
        Map map = generator.generate(WIDTH, HEIGHT);
        long waterCount = countTileType(map, WaterTile.class);
        assertTrue(waterCount > 0, "Map should contain at least some water tiles");
    }

    @Test
    void generate_ContainsAtLeastSomeGrassTiles() {
        Map map = generator.generate(WIDTH, HEIGHT);
        long grassCount = countTileType(map, GrassTile.class);
        assertTrue(grassCount > 0, "Map should contain at least some grass tiles");
    }

    @Test
    void generate_ContainsAtLeastSomeRoadTiles() {
        Map map = generator.generate(WIDTH, HEIGHT);
        long roadCount = countTileType(map, RoadTile.class);
        assertTrue(roadCount > 0, "Map should contain roads connecting cities and facilities");
    }

    // ── Road connections ──────────────────────────────────────────────────────

    @Test
    void generate_RoadConnectionsArePopulated() {
        // After generation, updateAllRoadConnections() should have been called,
        // meaning every road tile that has road neighbours knows about them.
        Map map = generator.generate(WIDTH, HEIGHT);
        Tile[][] tiles = map.getTiles();

        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                if (!(tiles[y][x] instanceof RoadTile)) continue;
                RoadTile road = (RoadTile) tiles[y][x];

                // Count actual road neighbours
                int actualNeighbours = 0;
                if (map.isInBounds(x, y + 1) && map.getTile(x, y + 1) instanceof RoadTile) actualNeighbours++;
                if (map.isInBounds(x, y - 1) && map.getTile(x, y - 1) instanceof RoadTile) actualNeighbours++;
                if (map.isInBounds(x + 1, y) && map.getTile(x + 1, y) instanceof RoadTile) actualNeighbours++;
                if (map.isInBounds(x - 1, y) && map.getTile(x - 1, y) instanceof RoadTile) actualNeighbours++;

                assertEquals(actualNeighbours, road.getConnections().size(),
                    "Road at (" + x + "," + y + ") connection count mismatch");
            }
        }
    }

    // ── Determinism ───────────────────────────────────────────────────────────

    @Test
    void generate_SameSeedProducesSameMap() {
        Map map1 = new MapGenerator(SEED, "simplex").generate(WIDTH, HEIGHT);
        Map map2 = new MapGenerator(SEED, "simplex").generate(WIDTH, HEIGHT);

        Tile[][] t1 = map1.getTiles();
        Tile[][] t2 = map2.getTiles();

        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                assertEquals(t1[y][x].getClass(), t2[y][x].getClass(),
                    "Tile type at (" + x + "," + y + ") should be identical for same seed");
            }
        }
    }

    @Test
    void generate_DifferentSeedsProduceDifferentMaps() {
        Map map1 = new MapGenerator(11111L, "simplex").generate(WIDTH, HEIGHT);
        Map map2 = new MapGenerator(99999L, "simplex").generate(WIDTH, HEIGHT);

        int differences = 0;
        Tile[][] t1 = map1.getTiles();
        Tile[][] t2 = map2.getTiles();
        for (int y = 0; y < HEIGHT; y++)
            for (int x = 0; x < WIDTH; x++)
                if (!t1[y][x].getClass().equals(t2[y][x].getClass())) differences++;

        assertTrue(differences > 0, "Different seeds should produce different maps");
    }

    // ── Forest buffer ─────────────────────────────────────────────────────────

    @Test
    void generate_NoCityTileIsDirectlyNextToForest() {
        Map map = generator.generate(WIDTH, HEIGHT);
        Tile[][] tiles = map.getTiles();

        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                if (!(tiles[y][x] instanceof CityTile)) continue;
                // Check immediate 4 neighbours
                int[][] neighbours = {{x,y-1},{x,y+1},{x+1,y},{x-1,y}};
                for (int[] nb : neighbours) {
                    if (!map.isInBounds(nb[0], nb[1])) continue;
                    assertFalse(map.getTile(nb[0], nb[1]) instanceof ForestTile,
                        "Forest should not be immediately adjacent to a CityTile");
                }
            }
        }
    }

    // ── Getter/Setter ─────────────────────────────────────────────────────────

    @Test
    void getSeed_ReturnsCorrectSeed() {
        assertEquals(SEED, generator.getSeed());
    }

    @Test
    void setSeed_UpdatesSeed() {
        generator.setSeed(999L);
        assertEquals(999L, generator.getSeed());
    }

    @Test
    void getAlgorithm_ReturnsCorrectAlgorithm() {
        assertEquals("simplex", generator.getAlgorithm());
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private long countTileType(Map map, Class<?> type) {
        long count = 0;
        for (int y = 0; y < map.getHeight(); y++)
            for (int x = 0; x < map.getWidth(); x++)
                if (type.isInstance(map.getTile(x, y))) count++;
        return count;
    }
}
