package elte.games.model.core.map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ForestGrowthSystemTest {

    private ForestGrowthSystem growthSystem;
    private Map testMap; // Assuming you have a basic constructor like new Map(width, height)

    @BeforeEach
    void setUp() {
        growthSystem = new ForestGrowthSystem();

        // 1. Create the empty map using the default constructor
        testMap = new Map();

        // 2. Tell the map its dimensions
        testMap.setWidth(3);
        testMap.setHeight(3);

        // 3. Manually create the empty 2D array for the tiles
        // Note: In a 2D array, the first bracket is usually the Y-axis (rows),
        // and the second is the X-axis (columns).
        Tile[][] startingGrid = new Tile[3][3];

        // 4. Fill our array with GrassTiles
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                startingGrid[y][x] = new GrassTile(x, y);
            }
        }

        // 5. Inject the fully built grid into the Map!
        testMap.setTiles(startingGrid);
    }

    @Test
    void testGrassConvertsToForestNearMatureTree() {
        // Arrange: Place a mature forest in the center
        ForestTile matureForest = new ForestTile(1, 1);
        matureForest.setTreeCount(4); // Using your exact setter!
        testMap.setTile(1, 1, matureForest);

        // Act: Run the growth system once
        growthSystem.update(testMap);

        // Assert: The grass at (0, 0) should now be a forest
        Tile neighborTile = testMap.getTile(0, 0);
        assertTrue(neighborTile instanceof ForestTile, "Neighboring grass should convert to a ForestTile.");


        assertEquals(1, ((ForestTile) neighborTile).getTreeCount(), "New forest should start with 1 trees.");
    }

    @Test
    void testGrassIgnoresYoungForest() {
        // Arrange: Place a young (3-tree) forest in the center (1, 1)
        ForestTile youngForest = new ForestTile(1, 1);
        setTreeCountForTest(youngForest, 3);
        testMap.setTile(1, 1, youngForest);

        // Act
        growthSystem.update(testMap);

        // Assert: The grass at (0, 0) should remain grass
        Tile neighborTile = testMap.getTile(0, 0);
        assertTrue(neighborTile instanceof GrassTile, "Grass should not convert if the neighbor is not fully mature.");
    }

    @Test
    void testZeroTreeForestGrowsAfterTwoDays() {
        // Arrange: Center is mature forest. Top-left is a 0-tree forest.
        ForestTile matureForest = new ForestTile(1, 1);
        matureForest.setTreeCount(4);
        testMap.setTile(1, 1, matureForest);

        ForestTile saplingTile = new ForestTile(0, 0);
        saplingTile.setTreeCount(0);
        testMap.setTile(0, 0, saplingTile);

        // Act & Assert
        growthSystem.update(testMap); // Day 1 passes
        assertEquals(0, saplingTile.getTreeCount(), "Should not grow on day 1.");

        growthSystem.update(testMap); // Day 2 passes
        assertEquals(1, saplingTile.getTreeCount(), "Should grow to 1 tree on day 2.");
    }

    @Test
    void testYoungForestGrowsNaturallyAfterFourDays() {
        // Arrange: A 1-tree forest with NO mature neighbors
        ForestTile youngForest = new ForestTile(1, 1);
        setTreeCountForTest(youngForest, 1);
        testMap.setTile(1, 1, youngForest);

        // Act: Fast forward 3 days
        for (int i = 0; i < 3; i++) {
            growthSystem.update(testMap);
        }

        // Assert: Still 1 tree
        assertEquals(1, youngForest.getTreeCount(), "Should not grow before 4 days.");

        // Act: Day 4
        growthSystem.update(testMap);

        // Assert: Grew to 2 trees
        assertEquals(2, youngForest.getTreeCount(), "Should grow to 2 trees on day 4.");
    }

    @Test
    void testForestMaxCapacity() {
        // Arrange: A fully mature forest
        ForestTile matureForest = new ForestTile(1, 1);
        setTreeCountForTest(matureForest, 4);
        testMap.setTile(1, 1, matureForest);

        // Act: Fast forward 10 days
        for (int i = 0; i < 10; i++) {
            growthSystem.update(testMap);
        }

        // Assert: Still 4 trees
        assertEquals(4, matureForest.getTreeCount(), "Tree count should never exceed 4.");
    }

    // --- Helper method for testing ---
    // If your ForestTile doesn't have a setTreeCount() method, you might need
    // to call addTree() multiple times in your test setup to prepare the tile!
    private void setTreeCountForTest(ForestTile tile, int desiredCount) {
        while (tile.getTreeCount() < desiredCount) {
            tile.addTree(); // Assuming this bypasses the timer for manual setup
        }
    }
}
