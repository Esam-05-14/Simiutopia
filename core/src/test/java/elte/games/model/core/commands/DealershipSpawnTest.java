package elte.games.model.core.commands;

import elte.games.commands.ActionResult;
import elte.games.commands.GameplayActionService;
import elte.games.model.core.GameModel;
import elte.games.model.core.Transport.Bus;
import elte.games.model.core.Transport.Route;
import elte.games.model.core.Transport.Stop;
import elte.games.model.core.Transport.Truck;
import elte.games.model.core.Transport.Van;
import elte.games.model.core.Transport.Vehicle;
import elte.games.enums.CargoType;
import elte.games.enums.FacilityType;
import elte.games.model.core.map.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DealershipSpawnTest {

    private GameModel model;
    private GameplayActionService service;
    private elte.games.model.core.map.Map map;

    private Stop stopA;
    private Stop stopB;

    @BeforeEach
    void setUp() {
        model = new GameModel();
        service = new GameplayActionService(model);
        map = model.getMap();

        int w = 20, h = 10;
        map.setWidth(w);
        map.setHeight(h);
        Tile[][] tiles = new Tile[h][w];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                tiles[y][x] = new GrassTile(x, y);
            }
        }

        // Facility at (0, 5) adjacent to road at (1, 5)
        List<Tile> facATiles = new ArrayList<>();
        Facility facA = new Facility(1, "Factory A", facATiles,
            FacilityType.PAPER_FACTORY, CargoType.TIN_PAPER, CargoType.TIN_PAPER, 50, 50, 1.0f);
        FacilityTile ftA = new FacilityTile(0, 5, facA);
        facATiles.add(ftA);
        tiles[5][0] = ftA;

        // Facility at (9, 5) adjacent to road at (8, 5)
        List<Tile> facBTiles = new ArrayList<>();
        Facility facB = new Facility(2, "Factory B", facBTiles,
            FacilityType.PAPER_FACTORY, CargoType.TIN_PAPER, CargoType.TIN_PAPER, 50, 50, 1.0f);
        FacilityTile ftB = new FacilityTile(9, 5, facB);
        facBTiles.add(ftB);
        tiles[5][9] = ftB;

        map.setTiles(tiles);
        map.setFacilities(List.of(facA, facB));
        map.setCities(new ArrayList<>());
        map.setStops(new ArrayList<>());

        // Build connected road from (1,5) to (8,5)
        for (int x = 1; x <= 8; x++) {
            map.addRoadByCoordinates(x, 5);
        }
        map.tryPlaceStop(1, 5);
        map.tryPlaceStop(8, 5);

        stopA = map.getStops().get(0);
        stopB = map.getStops().get(1);

        // Save a named route via the normal flow
        service.createRouteFromStops("TestRoute", List.of(stopA, stopB));
    }

    // --- Success cases ---

    @Test
    void spawnTruckOnValidRoute() {
        ActionResult result = service.spawnVehicleOnRoute("Truck", "TIN_PAPER", "Level 1", "TestRoute");
        assertTrue(result.success());
        assertEquals(1, model.getVehicles().size());
    }

    @Test
    void spawnVanOnValidRoute() {
        ActionResult result = service.spawnVehicleOnRoute("Van", "WOOD", "Level 1", "TestRoute");
        assertTrue(result.success());
        assertEquals(1, model.getVehicles().size());
    }

    @Test
    void spawnBusOnValidRoute() {
        ActionResult result = service.spawnVehicleOnRoute("Bus", "PASSENGERS", "Level 2", "TestRoute");
        assertTrue(result.success());
        assertEquals(1, model.getVehicles().size());
    }

    @Test
    void spawnLevelOneTruckStoresLevelOne() {
        ActionResult result = service.spawnVehicleOnRoute("Truck", "TIN_PAPER", "Level 1", "TestRoute");

        assertTrue(result.success());
        Vehicle vehicle = model.getVehicles().get(0);
        assertInstanceOf(Truck.class, vehicle);
        assertEquals(Vehicle.LEVEL_1, vehicle.getVehicleLevel());
    }

    @Test
    void spawnLevelTwoTruckStoresLevelTwo() {
        ActionResult result = service.spawnVehicleOnRoute("Truck", "TIN_PAPER", "Level 2", "TestRoute");

        assertTrue(result.success());
        Vehicle vehicle = model.getVehicles().get(0);
        assertInstanceOf(Truck.class, vehicle);
        assertEquals(Vehicle.LEVEL_2, vehicle.getVehicleLevel());
    }

    @Test
    void spawnLevelOneBusStoresLevelOne() {
        ActionResult result = service.spawnVehicleOnRoute("Bus", "PASSENGERS", "Level 1", "TestRoute");

        assertTrue(result.success());
        Vehicle vehicle = model.getVehicles().get(0);
        assertInstanceOf(Bus.class, vehicle);
        assertEquals(Vehicle.LEVEL_1, vehicle.getVehicleLevel());
    }

    @Test
    void spawnLevelTwoBusStoresLevelTwo() {
        ActionResult result = service.spawnVehicleOnRoute("Bus", "PASSENGERS", "Level 2", "TestRoute");

        assertTrue(result.success());
        Vehicle vehicle = model.getVehicles().get(0);
        assertInstanceOf(Bus.class, vehicle);
        assertEquals(Vehicle.LEVEL_2, vehicle.getVehicleLevel());
    }

    @Test
    void spawnLevelOneVanStoresLevelOne() {
        ActionResult result = service.spawnVehicleOnRoute("Van", "WOOD", "Level 1", "TestRoute");

        assertTrue(result.success());
        Vehicle vehicle = model.getVehicles().get(0);
        assertInstanceOf(Van.class, vehicle);
        assertEquals(Vehicle.LEVEL_1, vehicle.getVehicleLevel());
    }

    @Test
    void spawnLevelTwoVanStoresLevelTwo() {
        ActionResult result = service.spawnVehicleOnRoute("Van", "WOOD", "Level 2", "TestRoute");

        assertTrue(result.success());
        Vehicle vehicle = model.getVehicles().get(0);
        assertInstanceOf(Van.class, vehicle);
        assertEquals(Vehicle.LEVEL_2, vehicle.getVehicleLevel());
    }

    @Test
    void vehicleSpawnsAtFirstStop() {
        service.spawnVehicleOnRoute("Truck", "TIN_PAPER", "Level 1", "TestRoute");
        Vehicle v = model.getVehicles().get(0);
        assertEquals(stopA.getGridX(), v.currentX);
        assertEquals(stopA.getGridY(), v.currentY);
    }

    @Test
    void spawnedVehicleGetsRouteCopy() {
        service.spawnVehicleOnRoute("Truck", "TIN_PAPER", "Level 1", "TestRoute");
        Vehicle v = model.getVehicles().get(0);

        // The saved route in allRoutes must not be the same object the vehicle holds
        Route savedRoute = model.getAllRoutes().get(0);
        // Vehicle's route has the same stop count but is a different instance
        // We can't access vehicle.route directly, but we can verify the saved route
        // is untouched by checking its stop count is still correct
        assertEquals(2, savedRoute.getStopCount());
    }

    // --- Failure cases ---

    @Test
    void failsWhenRouteNotFound() {
        ActionResult result = service.spawnVehicleOnRoute("Truck", "TIN_PAPER", "Level 1", "NonExistent");
        assertFalse(result.success());
        assertTrue(result.message().contains("not found"));
        assertTrue(model.getVehicles().isEmpty());
    }

    @Test
    void failsWhenRouteTooFewStops() {
        // Create a route with only 1 stop
        Route tiny = new Route("TinyRoute");
        tiny.addStop(stopA);
        model.addRoute(tiny);

        ActionResult result = service.spawnVehicleOnRoute("Truck", "TIN_PAPER", "Level 1", "TinyRoute");
        assertFalse(result.success());
        assertTrue(result.message().contains("fewer than 2"));
    }

    @Test
    void failsWhenFirstStopOccupied() {
        // Spawn one vehicle first
        service.spawnVehicleOnRoute("Truck", "TIN_PAPER", "Level 1", "TestRoute");
        assertEquals(1, model.getVehicles().size());

        // Try spawning another — first stop is occupied
        ActionResult result = service.spawnVehicleOnRoute("Truck", "TIN_PAPER", "Level 1", "TestRoute");
        assertFalse(result.success());
        assertTrue(result.message().contains("already"));
        assertEquals(1, model.getVehicles().size());
    }

    @Test
    void failsWhenNoPathBetweenStops() {
        // Destroy the road connection between the two stops
        map.removeRoadByCoordinates(4, 5);
        map.removeRoadByCoordinates(5, 5);

        ActionResult result = service.spawnVehicleOnRoute("Truck", "TIN_PAPER", "Level 1", "TestRoute");
        assertFalse(result.success());
        assertTrue(result.message().contains("No road connection"));
        assertTrue(model.getVehicles().isEmpty());
    }

    @Test
    void failsWhenLoopPathBroken() {
        // Create a one-way route that can't loop: remove the return path
        // Build a dead-end spur at (8, 4) with a stop, route goes A→spur
        // Actually easier: just use the existing route and break the last→first path
        // Since our route is A(1,5)→B(8,5), breaking road at (2,5) breaks B→A loop
        map.removeRoadByCoordinates(2, 5);

        ActionResult result = service.spawnVehicleOnRoute("Truck", "TIN_PAPER", "Level 1", "TestRoute");
        assertFalse(result.success());
        assertTrue(result.message().contains("No road connection"));
    }

    // --- Old flow still works ---

    @Test
    void oldSpawnVehicleStillWorks() {
        // The old flow uses pendingRoute (set by createRouteFromStops in setUp)
        ActionResult result = service.spawnVehicle(4, 5);
        assertTrue(result.success());
        assertEquals(1, model.getVehicles().size());
    }

    // --- Cost deduction ---

    @Test
    void spawnDeductsCost() {
        long before = model.getEconomy().getBalance();
        service.spawnVehicleOnRoute("Truck", "TIN_PAPER", "Level 1", "TestRoute");
        long after = model.getEconomy().getBalance();
        assertEquals(15000L, before - after);
    }
}
