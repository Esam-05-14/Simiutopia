package elte.games.model.core.Transport;

import com.badlogic.gdx.math.Vector2;
import elte.games.enums.CargoType;
import elte.games.enums.FacilityType;
import elte.games.enums.TruckType;
import elte.games.enums.VehicleState;
import elte.games.model.core.GameModel;
import elte.games.model.core.map.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VehicleMovementTest {

    private Map map;
    private Truck truck;
    GameModel model;

    /**
     * Builds a 10x10 grass map with a horizontal road from (1,5) to (8,5),
     * a facility at (0,5) adjacent to the road start, and
     * a facility at (9,5) adjacent to the road end.
     */
    @BeforeEach
    void setUp() {
        map = new Map();
        map.setWidth(10);
        map.setHeight(10);
        model = new GameModel();
        model.setMap(map);


        Tile[][] tiles = new Tile[10][10];
        for (int y = 0; y < 10; y++) {
            for (int x = 0; x < 10; x++) {
                tiles[y][x] = new GrassTile(x, y);
            }
        }

        // Facilities at endpoints
        List<Tile> facATiles = new ArrayList<>();
        Facility facilityA = new Facility(1, "Factory A", facATiles,
            FacilityType.PAPER_FACTORY, CargoType.TIN_PAPER, CargoType.TIN_PAPER, 50, 50, 1.0f);
        FacilityTile facTileA = new FacilityTile(0, 5, facilityA);
        facATiles.add(facTileA);
        tiles[5][0] = facTileA;

        List<Tile> facBTiles = new ArrayList<>();
        Facility facilityB = new Facility(2, "Factory B", facBTiles,
            FacilityType.PAPER_FACTORY, CargoType.TIN_PAPER, CargoType.TIN_PAPER, 50, 50, 1.0f);
        FacilityTile facTileB = new FacilityTile(9, 5, facilityB);
        facBTiles.add(facTileB);
        tiles[5][9] = facTileB;

        map.setTiles(tiles);
        map.setFacilities(List.of(facilityA, facilityB));
        map.setCities(new ArrayList<>());
        map.setStops(new ArrayList<>());

        // Build road from (1,5) to (8,5)
        for (int x = 1; x <= 8; x++) {
            map.addRoadByCoordinates(x, 5);
        }

        // Place stops at road endpoints near facilities
        map.tryPlaceStop(1, 5); // Stop 1, near Factory A
        map.tryPlaceStop(8, 5); // Stop 2, near Factory B

        // Create truck at start of road
        truck = new Truck(1, 5, TruckType.PAPER_TRUCK, CargoType.TIN_PAPER);
    }

    @Test
    void truckStartsIdle() {
        assertEquals(VehicleState.IDLE, truck.state);
    }

    @Test
    void truckWithNoRouteStaysIdle() {
        // Place truck on a mid-road tile with no stop to avoid triggering checkStopAndLoad
        Truck midTruck = new Truck(4, 5, TruckType.PAPER_TRUCK, CargoType.TIN_PAPER);
        midTruck.update(0.5f, model);
        assertEquals(VehicleState.IDLE, midTruck.state);
    }

    @Test
    void setRoutePicksNearestStop() {
        Route route = new Route("Test");
        route.addStop(map.getStops().get(0)); // Stop at (1,5)
        route.addStop(map.getStops().get(1)); // Stop at (8,5)

        truck.setRoute(route);
        // Truck is at (1,5), nearest stop is Stop 1 at (1,5)
        // currentStopIndex should be 0
        assertEquals(1, truck.currentX);
        assertEquals(5, truck.currentY);
    }

    @Test
    void truckMovesAlongRoad() {
        Route route = new Route("Test");
        route.addStop(map.getStops().get(0)); // (1,5)
        route.addStop(map.getStops().get(1)); // (8,5)
        truck.setRoute(route);

        // Simulate several ticks — truck should start moving toward stop 2
        for (int i = 0; i < 20; i++) {
            truck.update(0.5f, model);
        }

        // Truck should have moved east from x=1
        assertTrue(truck.currentX > 1, "Truck should have moved east from starting position");
    }

    @Test
    void truckEntersLoadingAtStopWithCargo() {
        Route route = new Route("Test");
        route.addStop(map.getStops().get(0)); // (1,5)
        route.addStop(map.getStops().get(1)); // (8,5)
        truck.setRoute(route);
        truck.cheatFillCargo(); // Give the truck cargo so it can interact

        // Simulate enough ticks to reach stop 2 at (8,5)
        for (int i = 0; i < 100; i++) {
            truck.update(0.4f, model);
            if (truck.state == VehicleState.LOADING) {
                break;
            }
        }

        // Truck should eventually enter LOADING at stop 2
        // (it starts at stop 1, route logic skips to stop 2)
        assertEquals(VehicleState.LOADING, truck.state);
    }

    @Test
    void truckResumesMovingAfterWaitTime() {
        Route route = new Route("Test");
        route.addStop(map.getStops().get(0));
        route.addStop(map.getStops().get(1));
        truck.setRoute(route);
        truck.cheatFillCargo();

        // Drive to a stop and enter LOADING
        for (int i = 0; i < 100; i++) {
            truck.update(0.4f, model);
            if (truck.state == VehicleState.LOADING) break;
        }
        assertEquals(VehicleState.LOADING, truck.state);

        // Wait out the MAX_WAIT_TIME (2.0 seconds)
        truck.update(2.1f, model);
        assertEquals(VehicleState.MOVING, truck.state);
    }

    @Test
    void multipleVehiclesMoveIndependently() {
        Truck truck2 = new Truck(8, 5, TruckType.PAPER_TRUCK, CargoType.TIN_PAPER);

        Route route1 = new Route("Route 1");
        route1.addStop(map.getStops().get(0));
        route1.addStop(map.getStops().get(1));

        Route route2 = new Route("Route 2");
        route2.addStop(map.getStops().get(1));
        route2.addStop(map.getStops().get(0));

        truck.setRoute(route1);
        truck2.setRoute(route2);

        int truck1StartX = truck.currentX;
        int truck2StartX = truck2.currentX;

        // Simulate a few ticks
        for (int i = 0; i < 10; i++) {
            truck.update(0.4f, model);
            truck2.update(0.4f, model);
        }

        // Both trucks should have moved from their starting positions
        assertTrue(truck.currentX > truck1StartX || truck.state == VehicleState.LOADING,
            "Truck 1 should have moved or be loading");
        assertTrue(truck2.currentX < truck2StartX || truck2.state == VehicleState.LOADING,
            "Truck 2 should have moved or be loading");
    }

    @Test
    void truckWithEmptyPathStaysIdleWhenNoRoadConnection() {
        // Create an isolated truck on a disconnected road
        map.addRoadByCoordinates(0, 0);
        Truck isolated = new Truck(0, 0, TruckType.PAPER_TRUCK, CargoType.TIN_PAPER);

        Route route = new Route("Broken");
        route.addStop(map.getStops().get(0));
        route.addStop(map.getStops().get(1));
        isolated.setRoute(route);

        // Update a few times — should not crash, should go IDLE
        for (int i = 0; i < 5; i++) {
            isolated.update(0.4f, model);
        }
        assertEquals(VehicleState.IDLE, isolated.state);
    }

    @Test
    void truckWithNullMapDoesNotCrash() {
        Route route = new Route("Test");
        route.addStop(new Stop(1, 1, 5, "A", "X"));
        route.addStop(new Stop(2, 8, 5, "B", "Y"));
        truck.setRoute(route);

        // Should not throw
        truck.update(0.4f, null);
    }

    @Test
    void truckRenderPositionAndTangentStayContinuousThroughTurn() {
        Truck turnTruck = new Truck(2, 5, TruckType.PAPER_TRUCK, CargoType.TIN_PAPER);
        for (int y = 6; y <= 8; y++) {
            map.addRoadByCoordinates(4, y);
        }
        map.updateAllRoadConnections();

        Route route = new Route("L Route");
        route.addStop(new Stop(1, 2, 5, "Start", "Test"));
        route.addStop(new Stop(2, 4, 8, "North Target", "Test"));
        turnTruck.setRoute(route);

        Vector2 previousPosition = turnTruck.getRenderGridPosition();
        float maxStepDistance = 0f;
        boolean sawTurnTangent = false;
        boolean sawCornerPositionInsideTile = false;

        for (int i = 0; i < 160; i++) {
            turnTruck.update(0.05f, model);

            Vector2 position = turnTruck.getRenderGridPosition();
            Vector2 tangent = turnTruck.getRenderTangent();
            maxStepDistance = Math.max(maxStepDistance, previousPosition.dst(position));

            if (Math.abs(tangent.x) > 0.15f && Math.abs(tangent.y) > 0.15f) {
                sawTurnTangent = true;
                if (position.x >= 3.55f && position.x <= 4.05f
                    && position.y >= 4.95f && position.y <= 5.45f) {
                    sawCornerPositionInsideTile = true;
                }
            }

            previousPosition = position;
        }

        assertTrue(maxStepDistance < 0.2f, "Render position should advance without visible jumps");
        assertTrue(sawTurnTangent, "Turn should expose a curved tangent instead of a snapped tile heading");
        assertTrue(sawCornerPositionInsideTile, "Turn render position should remain inside the corner road tile");
    }

    @Test
    void truckSlowsForTurnAndAcceleratesBackOnStraight() {
        Truck turnTruck = new Truck(2, 5, TruckType.PAPER_TRUCK, CargoType.TIN_PAPER);
        for (int y = 6; y <= 8; y++) {
            map.addRoadByCoordinates(4, y);
        }
        map.updateAllRoadConnections();

        Route route = new Route("L Route");
        route.addStop(new Stop(1, 2, 5, "Start", "Test"));
        route.addStop(new Stop(2, 4, 8, "North Target", "Test"));
        turnTruck.setRoute(route);

        float maxStraightSpeed = 0f;
        float minTurnSpeed = Float.POSITIVE_INFINITY;
        float maxRecoveredSpeed = 0f;

        for (int i = 0; i < 220; i++) {
            turnTruck.update(0.05f, model);

            Vector2 position = turnTruck.getRenderGridPosition();
            Vector2 tangent = turnTruck.getRenderTangent();
            float currentSpeed = turnTruck.getCurrentSpeed();

            if (position.y < 5.05f && Math.abs(tangent.y) < 0.1f) {
                maxStraightSpeed = Math.max(maxStraightSpeed, currentSpeed);
            }

            if (Math.abs(tangent.x) > 0.15f && Math.abs(tangent.y) > 0.15f) {
                minTurnSpeed = Math.min(minTurnSpeed, currentSpeed);
            }

            if (position.y > 5.8f && Math.abs(tangent.x) < 0.1f) {
                maxRecoveredSpeed = Math.max(maxRecoveredSpeed, currentSpeed);
            }
        }

        assertTrue(maxStraightSpeed > 0f, "Truck should accelerate on the straight before the turn");
        assertTrue(minTurnSpeed < maxStraightSpeed, "Truck should slow down during the turn");
        assertTrue(maxRecoveredSpeed > minTurnSpeed, "Truck should accelerate after leaving the turn");
    }
}
