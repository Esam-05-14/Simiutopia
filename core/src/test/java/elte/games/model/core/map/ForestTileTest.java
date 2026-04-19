package elte.games.model.core.map;

import elte.games.model.core.enums.TileType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ForestTileTest {

    private ForestTile tile;

    @BeforeEach
    void setUp() {
        tile = new ForestTile(3, 4);
    }

    // ── Initial state ─────────────────────────────────────────────────────────

    @Test
    void newForestTile_StartsWithOneTree() {
        assertEquals(1, tile.getTreeCount());
    }

    @Test
    void newForestTile_IsNotCleared() {
        assertFalse(tile.isCleared());
    }

    @Test
    void newForestTile_IsNotBuildable() {
        assertFalse(tile.isBuildable(),
            "Uncleared forest should not be buildable");
    }

    @Test
    void newForestTile_HasCorrectTileType() {
        assertEquals(TileType.FOREST, tile.getType());
    }

    @Test
    void newForestTile_HasCorrectCoordinates() {
        assertEquals(3, tile.getGridX());
        assertEquals(4, tile.getGridY());
    }

    @Test
    void newForestTile_DaysWaitingStartsAtZero() {
        assertEquals(0, tile.getDaysWaiting());
    }

    // ── grow() ────────────────────────────────────────────────────────────────

    @Test
    void grow_IncrementsTreeCount() {
        tile.grow();
        assertEquals(2, tile.getTreeCount());
    }

    @Test
    void grow_DoesNotExceedFourTrees() {
        tile.setTreeCount(4);
        tile.grow();
        assertEquals(4, tile.getTreeCount(), "Tree count should never exceed 4");
    }

    @Test
    void grow_DoesNothingWhenCleared() {
        tile.clear();
        tile.grow();
        assertEquals(1, tile.getTreeCount(), "Cleared forest should not grow");
    }

    @Test
    void grow_ReachesMaxAfterThreeCallsFromDefault() {
        tile.grow(); // 2
        tile.grow(); // 3
        tile.grow(); // 4
        assertEquals(4, tile.getTreeCount());
        tile.grow(); // should stay at 4
        assertEquals(4, tile.getTreeCount());
    }

    // ── addTree() ─────────────────────────────────────────────────────────────

    @Test
    void addTree_IncrementsTreeCount() {
        tile.addTree();
        assertEquals(2, tile.getTreeCount());
    }

    @Test
    void addTree_DoesNotExceedFour() {
        tile.setTreeCount(4);
        tile.addTree();
        assertEquals(4, tile.getTreeCount());
    }

    // ── clear() ───────────────────────────────────────────────────────────────

    @Test
    void clear_MakesTileBuildable() {
        tile.clear();
        assertTrue(tile.isBuildable());
    }

    @Test
    void clear_SetsIsClearedToTrue() {
        tile.clear();
        assertTrue(tile.isCleared());
    }

    @Test
    void clear_BuildCostIsCorrect() {
        // Build cost for a forest tile is the clearing cost (50)
        assertEquals(50, tile.getBuildCost());
    }

    // ── daysWaiting ───────────────────────────────────────────────────────────

    @Test
    void incrementDays_IncreasesDaysWaiting() {
        tile.incrementDays();
        assertEquals(1, tile.getDaysWaiting());
    }

    @Test
    void incrementDays_AccumulatesCorrectly() {
        tile.incrementDays();
        tile.incrementDays();
        tile.incrementDays();
        assertEquals(3, tile.getDaysWaiting());
    }

    @Test
    void resetDays_SetsDaysToZero() {
        tile.incrementDays();
        tile.incrementDays();
        tile.resetDays();
        assertEquals(0, tile.getDaysWaiting());
    }

    // ── setTreeCount ──────────────────────────────────────────────────────────

    @Test
    void setTreeCount_UpdatesCount() {
        tile.setTreeCount(3);
        assertEquals(3, tile.getTreeCount());
    }

    @Test
    void setTreeCount_AllowsZero() {
        tile.setTreeCount(0);
        assertEquals(0, tile.getTreeCount());
    }
}
