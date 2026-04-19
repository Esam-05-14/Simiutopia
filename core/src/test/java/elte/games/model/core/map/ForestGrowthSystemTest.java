package elte.games.model.core.map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class ForestGrowthSystemTest {

    private ForestGrowthSystem system;
    private Map map;

    private static final int W = 10;
    private static final int H = 10;

    @BeforeEach
    void setUp() {
        system = new ForestGrowthSystem();
        map = buildGrassMap(W, H);
    }

    // ── Growth: existing forest trees ─────────────────────────────────────────

    @Test
    void update_ExistingForestGrowsAfterFourDays() {
        // Place a forest tile with 1 tree and tick 4 days
        ForestTile forest = new ForestTile(5, 5);
        forest.setTreeCount(1);
        map.setTile(5, 5, forest);

        for (int day = 0; day < 4; day++) system.update(map);

        ForestTile result = (ForestTile) map.getTile(5, 5);
        assertEquals(2, result.getTreeCount(),
            "Forest with 1 tree should grow to 2 trees after 4 days");
    }

    @Test
    void update_ForestDoesNotGrowBeforeFourDays() {
        ForestTile forest = new ForestTile(5, 5);
        forest.setTreeCount(1);
        map.setTile(5, 5, forest);

        for (int day = 0; day < 3; day++) system.update(map);

        ForestTile result = (ForestTile) map.getTile(5, 5);
        assertEquals(1, result.getTreeCount(),
            "Forest should not grow before 4 days have passed");
    }

    @Test
    void update_MaxTreeForestDoesNotGrow() {
        ForestTile forest = new ForestTile(5, 5);
        forest.setTreeCount(4);
        map.setTile(5, 5, forest);

        for (int day = 0; day < 10; day++) system.update(map);

        ForestTile result = (ForestTile) map.getTile(5, 5);
        assertEquals(4, result.getTreeCount(),
            "A fully grown forest (4 trees) should never grow further");
    }

    @Test
    void update_ForestWithZeroTreesGrowsAfterTwoDaysIfNearMatureForest() {
        // Place a max-density neighbour at (4, 5)
        ForestTile mature = new ForestTile(4, 5);
        mature.setTreeCount(4);
        map.setTile(4, 5, mature);

        // Place a 0-tree sapling at (5, 5)
        ForestTile sapling = new ForestTile(5, 5);
        sapling.setTreeCount(0);
        map.setTile(5, 5, sapling);

        for (int day = 0; day < 2; day++) system.update(map);

        ForestTile result = (ForestTile) map.getTile(5, 5);
        assertEquals(1, result.getTreeCount(),
            "A 0-tree sapling should get its first tree after 2 days with a mature neighbour");
    }

    @Test
    void update_ForestWithZeroTreesDoesNotGrowWithoutMatureNeighbour() {
        ForestTile sapling = new ForestTile(5, 5);
        sapling.setTreeCount(0);
        map.setTile(5, 5, sapling);

        for (int day = 0; day < 5; day++) system.update(map);

        ForestTile result = (ForestTile) map.getTile(5, 5);
        assertEquals(0, result.getTreeCount(),
            "A 0-tree sapling should not grow without a mature (4-tree) neighbour nearby");
    }

    // ── Spread: grass becomes forest ─────────────────────────────────────────

    @Test
    void update_GrassNextToMatureForestEventuallyBecomesForest() {
        // Place a max-density forest at (5, 5)
        ForestTile mature = new ForestTile(5, 5);
        mature.setTreeCount(4);
        map.setTile(5, 5, mature);

        // Grass at (6, 5) — adjacent
        assertTrue(map.getTile(6, 5) instanceof GrassTile);

        // Tick many days — spread is probabilistic in the implementation but the
        // current code spreads every day without a random check, so it should always
        // convert on day 1.
        system.update(map);

        assertTrue(map.getTile(6, 5) instanceof ForestTile,
            "Grass adjacent to a max-density forest should spread after one update");
    }

    @Test
    void update_GrassNotAdjacentToMatureForestDoesNotSpread() {
        // Mature forest at (0, 0), grass at (9, 9) — far away
        ForestTile mature = new ForestTile(0, 0);
        mature.setTreeCount(4);
        map.setTile(0, 0, mature);

        system.update(map);

        assertTrue(map.getTile(9, 9) instanceof GrassTile,
            "Grass far from any forest should not spontaneously become forest");
    }

    @Test
    void update_ForestDoesNotSpreadOntoRoadTile() {
        // Mature forest at (4, 5), road at (5, 5)
        ForestTile mature = new ForestTile(4, 5);
        mature.setTreeCount(4);
        map.setTile(4, 5, mature);
        map.setTile(5, 5, new RoadTile(5, 5));

        // Tick many days
        for (int day = 0; day < 20; day++) system.update(map);

        assertFalse(map.getTile(5, 5) instanceof ForestTile,
            "Forest should never spread onto a RoadTile");
        assertTrue(map.getTile(5, 5) instanceof RoadTile);
    }

    @Test
    void update_ForestDoesNotSpreadOntoCityTile() {
        ForestTile mature = new ForestTile(4, 5);
        mature.setTreeCount(4);
        map.setTile(4, 5, mature);

        City city = new City(1, "TestCity", new ArrayList<>());
        map.setTile(5, 5, new CityTile(5, 5, city));

        for (int day = 0; day < 20; day++) system.update(map);

        assertTrue(map.getTile(5, 5) instanceof CityTile,
            "Forest should never spread onto a CityTile");
    }

    @Test
    void update_ForestDoesNotSpreadOntoFacilityTile() {
        ForestTile mature = new ForestTile(4, 5);
        mature.setTreeCount(4);
        map.setTile(4, 5, mature);

        java.util.List<Tile> facTiles = new ArrayList<>();
        Facility fac = new Facility(1, "Test", facTiles,
            elte.games.model.core.enums.FacilityType.PAPER_FACTORY,
            elte.games.model.core.enums.CargoType.TIN_PAPER,
            elte.games.model.core.enums.CargoType.PROCESSED_PAPER,
            50, 50, 1.0f);
        map.setTile(5, 5, new FacilityTile(5, 5, fac));

        for (int day = 0; day < 20; day++) system.update(map);

        assertTrue(map.getTile(5, 5) instanceof FacilityTile,
            "Forest should never spread onto a FacilityTile");
    }

    // ── Days reset after growth ───────────────────────────────────────────────

    @Test
    void update_DaysWaitingResetsAfterGrowth() {
        ForestTile forest = new ForestTile(5, 5);
        forest.setTreeCount(1);
        map.setTile(5, 5, forest);

        for (int day = 0; day < 4; day++) system.update(map);

        // Tree count increased so daysWaiting should have reset to 0
        ForestTile result = (ForestTile) map.getTile(5, 5);
        assertEquals(0, result.getDaysWaiting(),
            "Days waiting should reset to 0 after a tree is added");
    }

    // ── Diagonal spread ───────────────────────────────────────────────────────

    @Test
    void update_MatureForestCanSpreadToDiagonalNeighbour() {
        // hasNearbyMatureForest checks all 8 Moore neighbours
        ForestTile mature = new ForestTile(4, 4);
        mature.setTreeCount(4);
        map.setTile(4, 4, mature);

        // Diagonal at (5, 5)
        system.update(map);

        // The diagonal grass at (5, 5) should now be a ForestTile
        // because hasNearbyMatureForest checks Moore (8-directional) neighbourhood.
        assertTrue(map.getTile(5, 5) instanceof ForestTile,
            "Mature forest can spread to a diagonally adjacent grass tile");
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private Map buildGrassMap(int w, int h) {
        Map m = new Map();
        m.setWidth(w);
        m.setHeight(h);
        Tile[][] tiles = new Tile[h][w];
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++)
                tiles[y][x] = new GrassTile(x, y);
        m.setTiles(tiles);
        m.setStops(new ArrayList<>());
        m.setCities(new ArrayList<>());
        m.setFacilities(new ArrayList<>());
        m.setRoads(new ArrayList<>());
        return m;
    }
}
