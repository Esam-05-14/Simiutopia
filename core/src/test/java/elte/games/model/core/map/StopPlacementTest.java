package elte.games.model.core.map;

import elte.games.model.core.enums.CargoType;
import elte.games.model.core.enums.FacilityType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StopPlacementTest {

    private Map map;

    @BeforeEach
    void setUp() {
        // Build a small 10x10 map with grass
        map = new Map();
        map.setWidth(10);
        map.setHeight(10);

        Tile[][] tiles = new Tile[10][10];
        for (int y = 0; y < 10; y++) {
            for (int x = 0; x < 10; x++) {
                tiles[y][x] = new GrassTile(x, y);
            }
        }
        map.setTiles(tiles);
        map.setCities(new ArrayList<>());
        map.setStops(new ArrayList<>());

        // Place a facility at (4, 5) so stops can be placed on adjacent roads
        List<Tile> facTiles = new ArrayList<>();
        Facility facility = new Facility(1, "Test Factory", facTiles,
            FacilityType.PAPER_FACTORY, CargoType.WOOD, CargoType.TIN_PAPER, 50, 50, 1.0f);
        FacilityTile facTile = new FacilityTile(4, 5, facility);
        facTiles.add(facTile);
        tiles[5][4] = facTile;
        map.setFacilities(List.of(facility));

        // Place a road at (5, 5) adjacent to the facility
        map.addRoadByCoordinates(5, 5);
    }

    @Test
    void stopPlacementSucceedsOnRoadNextToFacility() {
        Map.StopPlacementResult result = map.tryPlaceStop(5, 5);
        assertTrue(result.isSuccess());
        assertNotNull(result.getStop());
        assertEquals("Stop 1", result.getStop().getDisplayName());
        assertEquals("Test Factory", result.getStop().getNearbyTargetName());
    }

    @Test
    void stopPlacementFailsOnGrassTile() {
        Map.StopPlacementResult result = map.tryPlaceStop(7, 7);
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("roads"));
    }

    @Test
    void stopPlacementFailsOutsideBounds() {
        Map.StopPlacementResult result = map.tryPlaceStop(-1, -1);
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("bounds"));
    }

    @Test
    void stopPlacementFailsOnDuplicateLocation() {
        map.tryPlaceStop(5, 5);
        Map.StopPlacementResult result = map.tryPlaceStop(5, 5);
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("already has a stop"));
    }

    @Test
    void stopPlacementFailsOnRoadWithNoAdjacentZone() {
        // Place a road far from any facility/city
        map.addRoadByCoordinates(0, 0);
        Map.StopPlacementResult result = map.tryPlaceStop(0, 0);
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("next to"));
    }

    @Test
    void getStopsReturnsPlacedStops() {
        assertTrue(map.getStops().isEmpty());
        map.tryPlaceStop(5, 5);
        assertEquals(1, map.getStops().size());
    }

    @Test
    void hasStopAtReturnsTrueAfterPlacement() {
        assertFalse(map.hasStopAt(5, 5));
        map.tryPlaceStop(5, 5);
        assertTrue(map.hasStopAt(5, 5));
    }

    @Test
    void stopIdsIncrementCorrectly() {
        // Add a second road adjacent to the facility
        map.addRoadByCoordinates(4, 4);
        // Place a facility tile adjacent to (4,4) too — reuse existing at (4,5)

        Map.StopPlacementResult r1 = map.tryPlaceStop(5, 5);
        // Place another road next to the facility for a second stop
        map.addRoadByCoordinates(5, 4);
        // (5,4) is adjacent to facility at (4,5)? No, Manhattan distance = 2.
        // Use (4,4) which IS adjacent to facility at (4,5)
        Map.StopPlacementResult r2 = map.tryPlaceStop(4, 4);

        assertTrue(r1.isSuccess());
        assertTrue(r2.isSuccess());
        assertEquals(1, r1.getStop().getId());
        assertEquals(2, r2.getStop().getId());
    }
}
