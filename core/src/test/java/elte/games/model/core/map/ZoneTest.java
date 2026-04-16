package elte.games.model.core.map;

import elte.games.model.core.enums.TileType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class ZoneTest {

    // ---------------------------------------------------------
    // 1. MANUAL STUBS: Fake classes just for this test file
    // ---------------------------------------------------------

    // A fake Zone so we can instantiate the abstract class
    private static class DummyZone extends Zone {
        public DummyZone(int id, String name, List<Tile> occupiedTiles) {
            super(id, name, occupiedTiles);
        }

        @Override
        public void update(float delta) {
            // We don't care about update() for this test!
        }
    }

    // A fake Tile so we can control exactly what X and Y it returns
    private static class DummyTile extends Tile {


        public DummyTile(int x, int y) {
            super(x,y, TileType.FACILITY);
        }

        @Override
        public boolean isBuildable() {
            return false;
        }

        @Override
        public int getBuildCost() {
            return 0;
        }

        // Override the getters so the Zone reads our test coordinates

    }

    // ---------------------------------------------------------
    // 2. THE TESTS
    // ---------------------------------------------------------

    private DummyZone zone;

    @BeforeEach
    void setUp() {
        // Create our manual stub tiles
        Tile tile1 = new DummyTile(10, 20);
        Tile tile2 = new DummyTile(11, 20);

        // Put them in a list and create our DummyZone
        List<Tile> tiles = Arrays.asList(tile1, tile2);
        zone = new DummyZone(1, "Test Zone", tiles);

    }

    @Test
    void testHasTileAt_ReturnsTrue_WhenTileExists() {
        // Act & Assert: The zone owns tiles at (10, 20) and (11, 20)
        assertTrue(zone.hasTileAt(10, 20), "Should return true for first tile's coordinates");
        assertTrue(zone.hasTileAt(11, 20), "Should return true for second tile's coordinates");
    }

    @Test
    void testHasTileAt_ReturnsFalse_WhenTileDoesNotExist() {
        // Act & Assert: Test coordinates that are completely outside the zone
        assertFalse(zone.hasTileAt(99, 99), "Should return false for unknown coordinates");

        // Act & Assert: Test a close coordinate (right X, wrong Y)
        assertFalse(zone.hasTileAt(10, 21), "Should return false for incorrect Y coordinate");
    }

    @Test
    void testHasTileAt_ReturnsFalse_WhenZoneHasNoTiles() {
        // Arrange: Create a zone with an empty list
        DummyZone emptyZone = new DummyZone(2, "Empty Zone", new ArrayList<>());

        // Act & Assert: Should gracefully return false without crashing
        assertFalse(emptyZone.hasTileAt(10, 20), "Empty zone should always return false");
    }
}
