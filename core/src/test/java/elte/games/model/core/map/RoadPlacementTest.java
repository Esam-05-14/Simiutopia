package elte.games.model.core.map;


import elte.games.enums.CargoType;
import elte.games.enums.FacilityType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RoadPlacementTest {

    private Map map;

    @BeforeEach
    void setUp() {
        map = new Map();
        map.setWidth(10);
        map.setHeight(10);

        Tile[][] tiles = new Tile[10][10];
        for (int y = 0; y < 10; y++) {
            for (int x = 0; x < 10; x++) {
                tiles[y][x] = new GrassTile(x, y);
            }
        }
        // Place a water tile at (3, 3)
        tiles[3][3] = new WaterTile(3, 3, false);

        map.setTiles(tiles);
        map.setCities(new ArrayList<>());
        map.setFacilities(new ArrayList<>());
        map.setStops(new ArrayList<>());
    }

    @Test
    void addRoadOnGrassCreatesRoadTile() {
        map.addRoadByCoordinates(5, 5);
        Tile tile = map.getTile(5, 5);
        assertInstanceOf(RoadTile.class, tile);
    }

    @Test
    void addRoadOnWaterCreatesBridgeTile() {
        map.addRoadByCoordinates(3, 3);
        Tile tile = map.getTile(3, 3);
        assertInstanceOf(BridgeTile.class, tile);
    }

    @Test
    void addRoadOutOfBoundsDoesNothing() {
        map.addRoadByCoordinates(-1, -1);
        // Should not throw
        assertNull(map.getTile(-1, -1));
    }

    @Test
    void addRoadOnExistingRoadDoesNothing() {
        map.addRoadByCoordinates(5, 5);
        RoadTile first = (RoadTile) map.getTile(5, 5);
        map.addRoadByCoordinates(5, 5);
        RoadTile second = (RoadTile) map.getTile(5, 5);
        assertSame(first, second);
    }

    @Test
    void adjacentRoadsGetConnected() {
        map.addRoadByCoordinates(5, 5);
        map.addRoadByCoordinates(5, 6);

        RoadTile road1 = (RoadTile) map.getTile(5, 5);
        RoadTile road2 = (RoadTile) map.getTile(5, 6);

        // road1 is at y=5, road2 is at y=6
        // In addRoadByCoordinates: y-1 neighbor gets SOUTH, y+1 neighbor gets NORTH
        assertTrue(road1.getConnections().contains(elte.games.enums.Direction.NORTH));
        assertTrue(road2.getConnections().contains(elte.games.enums.Direction.SOUTH));
    }

    @Test
    void removeRoadRevertsToGrass() {
        map.addRoadByCoordinates(5, 5);
        assertInstanceOf(RoadTile.class, map.getTile(5, 5));

        map.removeRoadByCoordinates(5, 5);
        Tile tile = map.getTile(5, 5);
        assertInstanceOf(GrassTile.class, tile);
    }

    @Test
    void removeRoadDisconnectsNeighbors() {
        map.addRoadByCoordinates(5, 5);
        map.addRoadByCoordinates(5, 6);
        map.removeRoadByCoordinates(5, 5);

        RoadTile remaining = (RoadTile) map.getTile(5, 6);
        assertFalse(remaining.getConnections().contains(elte.games.enums.Direction.SOUTH));
    }

    @Test
    void removeRoadOnWaterRevertsToWater() {
        map.addRoadByCoordinates(3, 3);
        assertInstanceOf(BridgeTile.class, map.getTile(3, 3));

        map.removeRoadByCoordinates(3, 3);
        assertInstanceOf(WaterTile.class, map.getTile(3, 3));
    }

    @Test
    void removeNonRoadTileDoesNothing() {
        Tile before = map.getTile(7, 7);
        assertInstanceOf(GrassTile.class, before);
        map.removeRoadByCoordinates(7, 7);
        Tile after = map.getTile(7, 7);
        assertInstanceOf(GrassTile.class, after);
    }

    @Test
    void removeRoadWithStopDoesNotLeaveStopOnNonRoadTile() {
        List<Tile> facTiles = new ArrayList<>();
        Facility facility = new Facility(1, "Factory", facTiles,
            FacilityType.PAPER_FACTORY, CargoType.TIN_PAPER, CargoType.PROCESSED_PAPER, 50, 50, 1.0f);
        FacilityTile facilityTile = new FacilityTile(4, 5, facility);
        facTiles.add(facilityTile);
        map.setTile(4, 5, facilityTile);
        map.addRoadByCoordinates(5, 5);
        assertTrue(map.tryPlaceStop(5, 5).isSuccess());

        map.removeRoadByCoordinates(5, 5);

        assertInstanceOf(GrassTile.class, map.getTile(5, 5));
        assertFalse(map.hasStopAt(5, 5));
    }

    @Test
    void linearRoadPathConnectsAllTiles() {
        // Build a 5-tile horizontal road
        for (int x = 2; x <= 6; x++) {
            map.addRoadByCoordinates(x, 5);
        }
        // Middle tiles should have 2 connections (east and west)
        RoadTile middle = (RoadTile) map.getTile(4, 5);
        assertEquals(2, middle.getConnections().size());

        // End tiles should have 1 connection
        RoadTile leftEnd = (RoadTile) map.getTile(2, 5);
        assertEquals(1, leftEnd.getConnections().size());
    }
}
