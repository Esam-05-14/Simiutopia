package elte.games.model.core.map;

import elte.games.model.core.GameModel;
import elte.games.commands.ActionResult;
import elte.games.commands.GameplayActionService;
import elte.games.commands.GridPoint;
import elte.games.enums.BridgeType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BridgePlacementTest {

    private GameModel model;
    private GameplayActionService service;
    private Map map;

    /**
     * Builds a controlled 20x10 map:
     * Row 5: grass everywhere except water at x=5..8
     * So a horizontal bridge path from (3,5) to (10,5) crosses 4 water tiles.
     */
    @BeforeEach
    void setUp() {
        model = new GameModel();
        service = new GameplayActionService(model);
        map = model.getMap();

        // Replace the generated map with a controlled 20x10 grid
        int w = 20, h = 10;
        map.setWidth(w);
        map.setHeight(h);
        Tile[][] tiles = new Tile[h][w];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                tiles[y][x] = new GrassTile(x, y);
            }
        }
        // Water channel at row 5, columns 5-8
        for (int x = 5; x <= 8; x++) {
            tiles[5][x] = new WaterTile(x, 5, false);
        }
        // Vertical water channel at column 15, rows 3-6
        for (int y = 3; y <= 6; y++) {
            tiles[y][15] = new WaterTile(15, y, false);
        }
        map.setTiles(tiles);
        map.setCities(new ArrayList<>());
        map.setFacilities(new ArrayList<>());
        map.setStops(new ArrayList<>());
    }

    private List<GridPoint> horizontalPath(int startX, int endX, int y) {
        List<GridPoint> path = new ArrayList<>();
        int step = startX <= endX ? 1 : -1;
        for (int x = startX; x != endX + step; x += step) {
            path.add(new GridPoint(x, y));
        }
        return path;
    }

    private List<GridPoint> verticalPath(int x, int startY, int endY) {
        List<GridPoint> path = new ArrayList<>();
        int step = startY <= endY ? 1 : -1;
        for (int y = startY; y != endY + step; y += step) {
            path.add(new GridPoint(x, y));
        }
        return path;
    }

    // --- Type preservation ---

    @Test
    void woodenBridgePreservesTypeInPlacedTiles() {
        // Path: grass(3,5) grass(4,5) water(5,5) water(6,5) water(7,5) water(8,5) grass(9,5) grass(10,5)
        List<GridPoint> path = horizontalPath(3, 10, 5);
        ActionResult result = service.buildBridgePath(path, BridgeType.WOODEN);

        assertTrue(result.success());
        BridgeTile bt = (BridgeTile) map.getTile(6, 5);
        assertEquals(BridgeType.WOODEN, bt.getBridgeType());
    }

    @Test
    void concreteBridgePreservesType() {
        List<GridPoint> path = horizontalPath(3, 10, 5);
        ActionResult result = service.buildBridgePath(path, BridgeType.CONCRETE);

        assertTrue(result.success());
        BridgeTile bt = (BridgeTile) map.getTile(6, 5);
        assertEquals(BridgeType.CONCRETE, bt.getBridgeType());
    }

    @Test
    void suspensionBridgePreservesType() {
        List<GridPoint> path = horizontalPath(3, 10, 5);
        ActionResult result = service.buildBridgePath(path, BridgeType.SUSPENSION);

        assertTrue(result.success());
        BridgeTile bt = (BridgeTile) map.getTile(6, 5);
        assertEquals(BridgeType.SUSPENSION, bt.getBridgeType());
    }

    @Test
    void allWaterTilesGetCorrectType() {
        List<GridPoint> path = horizontalPath(3, 10, 5);
        service.buildBridgePath(path, BridgeType.SUSPENSION);

        for (int x = 5; x <= 8; x++) {
            Tile t = map.getTile(x, 5);
            assertInstanceOf(BridgeTile.class, t, "Tile at (" + x + ",5) should be BridgeTile");
            assertEquals(BridgeType.SUSPENSION, ((BridgeTile) t).getBridgeType());
        }
    }

    // --- Land tiles remain roads ---

    @Test
    void landTilesInPathBecomeRoads() {
        List<GridPoint> path = horizontalPath(3, 10, 5);
        service.buildBridgePath(path, BridgeType.WOODEN);

        // Tiles at x=3,4 and x=9,10 are on grass — should be regular RoadTile, not BridgeTile
        for (int x : new int[]{3, 4, 9, 10}) {
            Tile t = map.getTile(x, 5);
            assertInstanceOf(RoadTile.class, t);
            assertFalse(t instanceof BridgeTile, "Land tile at (" + x + ",5) should not be BridgeTile");
        }
    }

    // --- Orientation ---

    @Test
    void horizontalBridgeHasHorizontalOrientation() {
        List<GridPoint> path = horizontalPath(3, 10, 5);
        service.buildBridgePath(path, BridgeType.WOODEN);

        BridgeTile bt = (BridgeTile) map.getTile(6, 5);
        assertTrue(bt.isHorizontal());
    }

    @Test
    void verticalBridgeHasVerticalOrientation() {
        // Vertical water at column 15, rows 3-6
        List<GridPoint> path = verticalPath(15, 1, 8);
        ActionResult result = service.buildBridgePath(path, BridgeType.CONCRETE);

        assertTrue(result.success());
        BridgeTile bt = (BridgeTile) map.getTile(15, 4);
        assertFalse(bt.isHorizontal());
    }

    // --- Max distance enforcement ---

    @Test
    void woodenBridgeRejectsExcessiveWaterSpan() {
        // Create a wide water channel (25 tiles) exceeding WOODEN max of 20
        Tile[][] tiles = map.getTiles();
        for (int x = 2; x <= 26; x++) {
            if (x < map.getWidth()) {
                tiles[7][x] = new WaterTile(x, 7, false);
            }
        }

        // Need a wider map for this test — expand
        int w = 30, h = 10;
        Tile[][] wide = new Tile[h][w];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                wide[y][x] = new GrassTile(x, y);
            }
        }
        for (int x = 2; x <= 26; x++) {
            wide[7][x] = new WaterTile(x, 7, false);
        }
        map.setWidth(w);
        map.setHeight(h);
        map.setTiles(wide);

        // Path from land(0,7) -> land(1,7) -> 25 water tiles -> land(27,7) -> land(28,7)
        List<GridPoint> path = horizontalPath(0, 28, 7);
        ActionResult result = service.buildBridgePath(path, BridgeType.WOODEN);

        assertFalse(result.success());
        assertTrue(result.message().contains("WOODEN"));
        assertTrue(result.message().contains("max"));
    }

    @Test
    void suspensionBridgeAcceptsWideSpan() {
        // Same wide channel, but SUSPENSION has max 80 — should pass
        int w = 30, h = 10;
        Tile[][] wide = new Tile[h][w];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                wide[y][x] = new GrassTile(x, y);
            }
        }
        for (int x = 2; x <= 26; x++) {
            wide[7][x] = new WaterTile(x, 7, false);
        }
        map.setWidth(w);
        map.setHeight(h);
        map.setTiles(wide);

        List<GridPoint> path = horizontalPath(0, 28, 7);
        ActionResult result = service.buildBridgePath(path, BridgeType.SUSPENSION);

        assertTrue(result.success());
    }

    // --- Cost ---

    @Test
    void woodenBridgeUsesWoodenCost() {
        long balanceBefore = model.getEconomy().getBalance();
        List<GridPoint> path = horizontalPath(3, 10, 5); // 8 tiles
        service.buildBridgePath(path, BridgeType.WOODEN);
        long balanceAfter = model.getEconomy().getBalance();

        long expectedCost = 8L * BridgeType.WOODEN.getCostPerTile(); // 8 * 500 = 4000
        assertEquals(expectedCost, balanceBefore - balanceAfter);
    }

    @Test
    void suspensionBridgeUsesSuspensionCost() {
        long balanceBefore = model.getEconomy().getBalance();
        List<GridPoint> path = horizontalPath(3, 10, 5); // 8 tiles
        service.buildBridgePath(path, BridgeType.SUSPENSION);
        long balanceAfter = model.getEconomy().getBalance();

        long expectedCost = 8L * BridgeType.SUSPENSION.getCostPerTile(); // 8 * 5000 = 40000
        assertEquals(expectedCost, balanceBefore - balanceAfter);
    }

    // --- Null type ---

    @Test
    void nullBridgeTypeFailsSafely() {
        List<GridPoint> path = horizontalPath(3, 10, 5);
        ActionResult result = service.buildBridgePath(path, null);

        assertFalse(result.success());
        assertTrue(result.message().contains("no bridge type"));
    }

    @Test
    void bridgeRejectsPathWithNoWaterSpan() {
        List<GridPoint> path = horizontalPath(0, 4, 0);

        ActionResult result = service.buildBridgePath(path, BridgeType.WOODEN);

        assertFalse(result.success());
        assertTrue(result.message().contains("must span water"));
    }

    @Test
    void bridgeRejectsWaterEndpoint() {
        List<GridPoint> path = horizontalPath(5, 10, 5);

        ActionResult result = service.buildBridgePath(path, BridgeType.WOODEN);

        assertFalse(result.success());
        assertTrue(result.message().contains("valid land"));
    }

    @Test
    void bridgeRejectsNonContinuousSelectedPath() {
        List<GridPoint> path = List.of(
            new GridPoint(3, 5),
            new GridPoint(4, 5),
            new GridPoint(6, 5),
            new GridPoint(9, 5)
        );

        ActionResult result = service.buildBridgePath(path, BridgeType.WOODEN);

        assertFalse(result.success());
        assertTrue(result.message().contains("not continuous"));
    }

    @Test
    void bridgeRejectsInterruptedWaterCrossing() {
        map.setTile(6, 5, new GrassTile(6, 5));
        List<GridPoint> path = horizontalPath(3, 10, 5);

        ActionResult result = service.buildBridgePath(path, BridgeType.WOODEN);

        assertFalse(result.success());
        assertTrue(result.message().contains("water crossing must be continuous"));
    }

    @Test
    void bridgeRejectsSingleTileWaterSpan() {
        map.setTile(2, 4, new WaterTile(2, 4, false));
        List<GridPoint> path = horizontalPath(0, 4, 4);

        ActionResult result = service.buildBridgePath(path, BridgeType.WOODEN);

        assertFalse(result.success());
        assertTrue(result.message().contains("too short"));
    }

    // --- Normal road not affected ---

    @Test
    void normalRoadBuildStillWorks() {
        List<GridPoint> path = List.of(
            new GridPoint(0, 0),
            new GridPoint(1, 0),
            new GridPoint(2, 0)
        );
        ActionResult result = service.buildRoadPath(path);
        assertTrue(result.success());

        for (int x = 0; x <= 2; x++) {
            assertInstanceOf(RoadTile.class, map.getTile(x, 0));
            assertFalse(map.getTile(x, 0) instanceof BridgeTile);
        }
    }
}
