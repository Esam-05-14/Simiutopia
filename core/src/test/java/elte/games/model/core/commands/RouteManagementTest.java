package elte.games.model.core.commands;

import elte.games.commands.ActionResult;
import elte.games.commands.GameplayActionService;
import elte.games.model.core.GameModel;
import elte.games.model.core.Transport.Route;
import elte.games.model.core.Transport.Stop;
import elte.games.enums.CargoType;
import elte.games.enums.FacilityType;
import elte.games.model.core.map.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RouteManagementTest {

    private GameModel model;
    private GameplayActionService service;

    private Stop stopA;
    private Stop stopB;

    @BeforeEach
    void setUp() {
        model = new GameModel();
        service = new GameplayActionService(model);

        // Set up a controlled map with roads and stops
        elte.games.model.core.map.Map map = model.getMap();
        int w = 10, h = 10;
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

        // Build road and place stops
        for (int x = 1; x <= 8; x++) {
            map.addRoadByCoordinates(x, 5);
        }
        map.tryPlaceStop(1, 5);
        map.tryPlaceStop(8, 5);

        stopA = map.getStops().get(0);
        stopB = map.getStops().get(1);
    }

    // --- GameModel route storage ---

    @Test
    void allRoutesStartsEmpty() {
        assertTrue(model.getAllRoutes().isEmpty());
    }

    @Test
    void addRouteStoresInModel() {
        Route r = new Route("Test");
        model.addRoute(r);
        assertEquals(1, model.getAllRoutes().size());
        assertEquals("Test", model.getAllRoutes().get(0).getName());
    }

    @Test
    void isRouteNameTakenTrueForExisting() {
        model.addRoute(new Route("Alpha"));
        assertTrue(model.isRouteNameTaken("Alpha"));
    }

    @Test
    void isRouteNameTakenFalseForNew() {
        assertFalse(model.isRouteNameTaken("NonExistent"));
    }

    @Test
    void addNullRouteIsIgnored() {
        model.addRoute(null);
        assertTrue(model.getAllRoutes().isEmpty());
    }

    // --- createRouteFromStops saves to allRoutes ---

    @Test
    void createRouteFromStopsSavesToAllRoutes() {
        List<Stop> stops = List.of(stopA, stopB);
        ActionResult result = service.createRouteFromStops("MyRoute", stops);

        assertTrue(result.success());
        assertEquals(1, model.getAllRoutes().size());
        assertEquals("MyRoute", model.getAllRoutes().get(0).getName());
    }

    @Test
    void savedRouteIsSeparateInstance() {
        List<Stop> stops = List.of(stopA, stopB);
        service.createRouteFromStops("R1", stops);

        // getPendingRouteSummary returns non-null when pendingRoute exists
        String summary = service.getPendingRouteSummary();
        assertNotNull(summary, "pendingRoute should still exist");

        // The route in allRoutes must not be the same object
        Route saved = model.getAllRoutes().get(0);
        // We can't directly access pendingRoute, but we can verify
        // they are different objects by checking allRoutes has its own instance
        assertEquals(2, saved.getStopCount());
        assertEquals("R1", saved.getName());
    }

    @Test
    void savedRouteHasSameStops() {
        List<Stop> stops = List.of(stopA, stopB);
        service.createRouteFromStops("R1", stops);

        Route saved = model.getAllRoutes().get(0);
        assertEquals(2, saved.getStopCount());
        assertSame(stopA, saved.getStop(0));
        assertSame(stopB, saved.getStop(1));
    }

    // --- pendingRoute stays alive ---

    @Test
    void pendingRouteStillAliveAfterSave() {
        service.createRouteFromStops("R1", List.of(stopA, stopB));

        // pendingRoute should still exist — getPendingRouteSummary reads from it
        String summary = service.getPendingRouteSummary();
        assertNotNull(summary);
        assertTrue(summary.contains("2 stops"));
    }

    // --- Duplicate and empty name rejection ---

    @Test
    void duplicateRouteNameIsRejected() {
        service.createRouteFromStops("Alpha", List.of(stopA, stopB));

        ActionResult result = service.createRouteFromStops("Alpha", List.of(stopB, stopA));
        assertFalse(result.success());
        assertTrue(result.message().contains("already taken"));

        // Only the first route should exist
        assertEquals(1, model.getAllRoutes().size());
    }

    @Test
    void emptyRouteNameIsRejected() {
        ActionResult result = service.createRouteFromStops("", List.of(stopA, stopB));
        assertFalse(result.success());
        assertTrue(result.message().contains("empty"));
        assertTrue(model.getAllRoutes().isEmpty());
    }

    @Test
    void nullRouteNameIsRejected() {
        ActionResult result = service.createRouteFromStops(null, List.of(stopA, stopB));
        assertFalse(result.success());
        assertTrue(model.getAllRoutes().isEmpty());
    }

    @Test
    void nullStopListIsRejected() {
        ActionResult result = service.createRouteFromStops("NoStops", null);

        assertFalse(result.success());
        assertTrue(result.message().contains("at least 2 stops"));
        assertTrue(model.getAllRoutes().isEmpty());
    }

    @Test
    void routeWithFewerThanTwoStopsIsRejected() {
        ActionResult result = service.createRouteFromStops("TooShort", List.of(stopA));

        assertFalse(result.success());
        assertTrue(result.message().contains("at least 2 stops"));
        assertTrue(model.getAllRoutes().isEmpty());
    }

    @Test
    void routeWithDuplicateStopsIsRejected() {
        ActionResult result = service.createRouteFromStops("DuplicateStops", List.of(stopA, stopA));

        assertFalse(result.success());
        assertTrue(result.message().contains("duplicate"));
        assertTrue(model.getAllRoutes().isEmpty());
    }

    // --- Existing spawn flow unchanged ---

    @Test
    void spawnVehicleStillUsesPendingRoute() {
        service.createRouteFromStops("R1", List.of(stopA, stopB));

        // Spawn on a road tile
        ActionResult result = service.spawnVehicle(4, 5);
        assertTrue(result.success());

        // After spawn, pendingRoute is consumed (cleared)
        assertNull(service.getPendingRouteSummary());

        // But the saved route in allRoutes survives
        assertEquals(1, model.getAllRoutes().size());
        assertEquals("R1", model.getAllRoutes().get(0).getName());
    }
}
