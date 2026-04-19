package elte.games.model.core.map;

import elte.games.model.core.enums.BridgeType;
import elte.games.model.core.enums.Direction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class MapTest {

    private Map map;
    private static final int W = 10;
    private static final int H = 10;

    // Builds a flat 10x10 grass map before every test
    @BeforeEach
    void setUp() {
        map = new Map();
        map.setWidth(W);
        map.setHeight(H);
        Tile[][] tiles = new Tile[H][W];
        for (int y = 0; y < H; y++)
            for (int x = 0; x < W; x++)
                tiles[y][x] = new GrassTile(x, y);
        map.setTiles(tiles);
        map.setStops(new ArrayList<>());
        map.setCities(new ArrayList<>());
        map.setFacilities(new ArrayList<>());
        map.setRoads(new ArrayList<>());
    }

    // ── isInBounds ────────────────────────────────────────────────────────────

    @Test
    void isInBounds_ReturnsTrueForValidCoordinate() {
        assertTrue(map.isInBounds(0, 0));
        assertTrue(map.isInBounds(W - 1, H - 1));
        assertTrue(map.isInBounds(5, 5));
    }

    @Test
    void isInBounds_ReturnsFalseForNegativeCoordinate() {
        assertFalse(map.isInBounds(-1, 0));
        assertFalse(map.isInBounds(0, -1));
    }

    @Test
    void isInBounds_ReturnsFalseForCoordinatePastEdge() {
        assertFalse(map.isInBounds(W, 0));
        assertFalse(map.isInBounds(0, H));
    }

    // ── getTile / setTile ─────────────────────────────────────────────────────

    @Test
    void getTile_ReturnsCorrectTileAtPosition() {
        assertTrue(map.getTile(0, 0) instanceof GrassTile);
    }

    @Test
    void getTile_ReturnsNullForOutOfBounds() {
        assertNull(map.getTile(-1, 0));
        assertNull(map.getTile(W, 0));
    }

    @Test
    void setTile_ReplacesTileAtPosition() {
        map.setTile(3, 3, new WaterTile(3, 3, false));
        assertTrue(map.getTile(3, 3) instanceof WaterTile);
    }

    @Test
    void setTile_DoesNothingForOutOfBounds() {
        // Should not throw — just silently ignore
        assertDoesNotThrow(() -> map.setTile(-1, 0, new WaterTile(-1, 0, false)));
    }

    // ── addRoadByCoordinates ──────────────────────────────────────────────────

    @Test
    void addRoad_PlacesRoadTileOnGrass() {
        map.addRoadByCoordinates(5, 5);
        assertTrue(map.getTile(5, 5) instanceof RoadTile);
    }

    @Test
    void addRoad_DoesNotReplaceExistingRoad() {
        map.addRoadByCoordinates(5, 5);
        RoadTile first = (RoadTile) map.getTile(5, 5);
        map.addRoadByCoordinates(5, 5); // call again
        assertSame(first, map.getTile(5, 5), "Should not replace an existing road tile");
    }

    @Test
    void addRoad_ConnectsToAdjacentRoad() {
        // Place two adjacent roads
        map.addRoadByCoordinates(5, 5);
        map.addRoadByCoordinates(5, 6); // one tile south (y+1)

        RoadTile upper = (RoadTile) map.getTile(5, 5);
        RoadTile lower = (RoadTile) map.getTile(5, 6);

        // In this codebase's convention: y+1 = NORTH, y-1 = SOUTH (see updateAllRoadConnections)
        // So the upper road (5,5) connects NORTH toward (5,6), and lower (5,6) connects SOUTH toward (5,5)
        assertTrue(upper.getConnections().contains(Direction.NORTH),
            "Upper road should connect NORTH toward the lower road (y+1 = NORTH in this codebase)");
        assertTrue(lower.getConnections().contains(Direction.SOUTH),
            "Lower road should connect SOUTH toward the upper road (y-1 = SOUTH in this codebase)");
    }

    @Test
    void addRoad_PlacesBridgeTileOverWater() {
        map.setTile(5, 5, new WaterTile(5, 5, false));
        map.addRoadByCoordinates(5, 5);
        assertTrue(map.getTile(5, 5) instanceof BridgeTile,
            "Building a road over water should produce a BridgeTile");
    }

    @Test
    void addRoad_DoesNotBuildOnCityTile() {
        City city = new City(1, "TestCity", new ArrayList<>());
        map.setTile(5, 5, new CityTile(5, 5, city));
        map.addRoadByCoordinates(5, 5);
        assertTrue(map.getTile(5, 5) instanceof CityTile,
            "Should not overwrite a CityTile with a road");
    }

    // ── removeRoadByCoordinates ───────────────────────────────────────────────

    @Test
    void removeRoad_RestoresGrassTile() {
        map.addRoadByCoordinates(5, 5);
        map.removeRoadByCoordinates(5, 5);
        assertTrue(map.getTile(5, 5) instanceof GrassTile,
            "Removing a road on grass should restore a GrassTile");
    }

    @Test
    void removeRoad_RestoresWaterTileWhenBridgeRemoved() {
        map.setTile(5, 5, new WaterTile(5, 5, false));
        map.addRoadByCoordinates(5, 5); // becomes BridgeTile
        map.removeRoadByCoordinates(5, 5);
        assertTrue(map.getTile(5, 5) instanceof WaterTile,
            "Removing a bridge should restore a WaterTile");
    }

    @Test
    void removeRoad_DisconnectsNeighbouringRoads() {
        map.addRoadByCoordinates(5, 5);
        map.addRoadByCoordinates(5, 6);

        RoadTile lower = (RoadTile) map.getTile(5, 6);
        assertTrue(lower.getConnections().contains(Direction.SOUTH)); // y-1 = SOUTH

        map.removeRoadByCoordinates(5, 5);
        assertFalse(lower.getConnections().contains(Direction.SOUTH),
            "Removing a road should remove the connection from its neighbour");
    }

    @Test
    void removeRoad_DoesNothingOnNonRoadTile() {
        // Grass tile — should not throw or change anything
        assertDoesNotThrow(() -> map.removeRoadByCoordinates(5, 5));
        assertTrue(map.getTile(5, 5) instanceof GrassTile);
    }

    // ── canBuildBridge ────────────────────────────────────────────────────────

    @Test
    void canBuildBridge_ReturnsTrueForValidStraightBridge() {
        // Land ─ water ─ land
        map.setTile(2, 5, new WaterTile(2, 5, false));
        assertTrue(map.canBuildBridge(1, 5, 3, 5, BridgeType.WOODEN));
    }

    @Test
    void canBuildBridge_ReturnsFalseForDiagonalLine() {
        assertFalse(map.canBuildBridge(1, 1, 3, 3, BridgeType.WOODEN),
            "Bridge must be a straight horizontal or vertical line");
    }

    @Test
    void canBuildBridge_ReturnsFalseWhenTooLong() {
        // WOODEN max distance = 20. Place 25 water tiles.
        for (int x = 1; x <= 25; x++) map.setTile(x, 5, new WaterTile(x, 5, false));
        // Tries to span 25 water tiles — exceeds WOODEN max
        // Note: need the map to be wide enough; our test map is only 10 wide.
        // We'll use a bigger map for this test.
        Map bigMap = buildMapWithWater(50, 10, 1, 5, 26, 5);
        assertFalse(bigMap.canBuildBridge(0, 5, 27, 5, BridgeType.WOODEN),
            "Bridge should be rejected when it exceeds the max distance");
    }

    @Test
    void canBuildBridge_ReturnsFalseWhenStartIsWater() {
        map.setTile(2, 5, new WaterTile(2, 5, false));
        map.setTile(1, 5, new WaterTile(1, 5, false)); // start is water
        assertFalse(map.canBuildBridge(1, 5, 3, 5, BridgeType.WOODEN));
    }

    @Test
    void canBuildBridge_ReturnsFalseIfMiddleIsNotAllWater() {
        // Land ─ land ─ land (no water in the middle)
        assertFalse(map.canBuildBridge(1, 5, 3, 5, BridgeType.WOODEN),
            "Bridge middle tiles must all be water");
    }

    // ── buildBridge ───────────────────────────────────────────────────────────

    @Test
    void buildBridge_PlacesBridgeTilesOnWater() {
        map.setTile(2, 5, new WaterTile(2, 5, false));
        map.buildBridge(1, 5, 3, 5, BridgeType.WOODEN);
        assertTrue(map.getTile(2, 5) instanceof BridgeTile,
            "Water tiles between the endpoints should become BridgeTiles");
    }

    @Test
    void buildBridge_DoesNotReplaceEndpoints() {
        map.setTile(2, 5, new WaterTile(2, 5, false));
        map.buildBridge(1, 5, 3, 5, BridgeType.WOODEN);
        // Endpoints stay as grass
        assertTrue(map.getTile(1, 5) instanceof GrassTile);
        assertTrue(map.getTile(3, 5) instanceof GrassTile);
    }

    // ── tryPlaceStop ──────────────────────────────────────────────────────────

    @Test
    void tryPlaceStop_FailsOnNonRoadTile() {
        Map.StopPlacementResult result = map.tryPlaceStop(5, 5);
        assertFalse(result.isSuccess());
        assertNull(result.getStop());
    }

    @Test
    void tryPlaceStop_FailsIfNoAdjacentZone() {
        // Road with no city or facility next to it
        map.addRoadByCoordinates(5, 5);
        Map.StopPlacementResult result = map.tryPlaceStop(5, 5);
        assertFalse(result.isSuccess(),
            "Stop should be rejected when there is no adjacent city or facility");
    }

    @Test
    void tryPlaceStop_SucceedsOnRoadAdjacentToCity() {
        // Place a city at (5, 4), road at (5, 5) — they share an edge
        City city = new City(1, "TestCity", new ArrayList<>());
        CityTile ct = new CityTile(5, 4, city);
        map.setTile(5, 4, ct);
        map.addRoadByCoordinates(5, 5);

        Map.StopPlacementResult result = map.tryPlaceStop(5, 5);
        assertTrue(result.isSuccess(), result.getMessage());
        assertNotNull(result.getStop());
        assertEquals(5, result.getStop().getGridX());
        assertEquals(5, result.getStop().getGridY());
    }

    @Test
    void tryPlaceStop_FailsIfStopAlreadyExists() {
        City city = new City(1, "TestCity", new ArrayList<>());
        map.setTile(5, 4, new CityTile(5, 4, city));
        map.addRoadByCoordinates(5, 5);

        map.tryPlaceStop(5, 5); // first time — success
        Map.StopPlacementResult second = map.tryPlaceStop(5, 5); // second time — should fail
        assertFalse(second.isSuccess(), "Should not allow two stops on the same tile");
    }

    @Test
    void hasStopAt_ReturnsTrueAfterStopPlaced() {
        City city = new City(1, "TestCity", new ArrayList<>());
        map.setTile(5, 4, new CityTile(5, 4, city));
        map.addRoadByCoordinates(5, 5);
        map.tryPlaceStop(5, 5);

        assertTrue(map.hasStopAt(5, 5));
    }

    @Test
    void hasStopAt_ReturnsFalseWhenNoStop() {
        assertFalse(map.hasStopAt(5, 5));
    }

    // ── getNeighbours ─────────────────────────────────────────────────────────

    @Test
    void getNeighbours_ReturnsFourNeighboursForCentreTitle() {
        Tile centre = map.getTile(5, 5);
        assertEquals(4, map.getNeighbours(centre).size(),
            "A centre tile should have 4 neighbours");
    }

    @Test
    void getNeighbours_ReturnsFewerNeighboursForCornerTile() {
        Tile corner = map.getTile(0, 0);
        assertEquals(2, map.getNeighbours(corner).size(),
            "A corner tile should only have 2 neighbours");
    }

    // ── updateAllRoadConnections ──────────────────────────────────────────────

    @Test
    void updateAllRoadConnections_FixesConnectionsAfterManualTilePlacement() {
        // Manually place road tiles without using addRoadByCoordinates
        map.setTile(5, 5, new RoadTile(5, 5));
        map.setTile(5, 6, new RoadTile(5, 6));

        // Before update — connections are empty
        RoadTile upper = (RoadTile) map.getTile(5, 5);
        assertTrue(upper.getConnections().isEmpty());

        map.updateAllRoadConnections();

        // After update — connections are populated
        assertFalse(upper.getConnections().isEmpty(),
            "updateAllRoadConnections should populate connections for adjacent roads");
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    /** Builds a map of given dimensions and fills columns fromX..toX on row y with water. */
    private Map buildMapWithWater(int w, int h, int fromX, int y, int toX, int endX) {
        Map m = new Map();
        m.setWidth(w);
        m.setHeight(h);
        Tile[][] tiles = new Tile[h][w];
        for (int ry = 0; ry < h; ry++)
            for (int rx = 0; rx < w; rx++)
                tiles[ry][rx] = new GrassTile(rx, ry);
        for (int rx = fromX; rx <= toX; rx++)
            tiles[y][rx] = new WaterTile(rx, y, false);
        m.setTiles(tiles);
        m.setStops(new ArrayList<>());
        m.setCities(new ArrayList<>());
        m.setFacilities(new ArrayList<>());
        m.setRoads(new ArrayList<>());
        return m;
    }
}
