package elte.games.model.core.commands;

import elte.games.commands.ActionResult;
import elte.games.commands.GameplayActionService;
import elte.games.commands.GridPoint;
import elte.games.model.core.GameModel;
import elte.games.model.core.map.GrassTile;
import elte.games.model.core.map.Map;
import elte.games.model.core.map.RoadTile;
import elte.games.model.core.map.Tile;
import elte.games.model.core.map.WaterTile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameplayActionServiceValidationTest {

    private GameModel model;
    private GameplayActionService service;
    private Map map;

    @BeforeEach
    void setUp() {
        model = new GameModel();
        service = new GameplayActionService(model);
        map = new Map();
        map.setWidth(6);
        map.setHeight(6);

        Tile[][] tiles = new Tile[6][6];
        for (int y = 0; y < 6; y++) {
            for (int x = 0; x < 6; x++) {
                tiles[y][x] = new GrassTile(x, y);
            }
        }
        tiles[2][2] = new WaterTile(2, 2, false);

        map.setTiles(tiles);
        map.setCities(new ArrayList<>());
        map.setFacilities(new ArrayList<>());
        map.setStops(new ArrayList<>());
        model.setMap(map);
    }

    @Test
    void buildRoadPathRejectsEmptyPathWithoutCharging() {
        long balanceBefore = model.getEconomy().getBalance();

        ActionResult result = service.buildRoadPath(List.of());

        assertFalse(result.success());
        assertTrue(result.message().contains("empty"));
        assertEquals(balanceBefore, model.getEconomy().getBalance());
    }

    @Test
    void buildRoadPathRejectsOutOfBoundsPathWithoutCharging() {
        long balanceBefore = model.getEconomy().getBalance();

        ActionResult result = service.buildRoadPath(List.of(new GridPoint(-1, 0)));

        assertFalse(result.success());
        assertTrue(result.message().contains("bounds"));
        assertEquals(balanceBefore, model.getEconomy().getBalance());
    }

    @Test
    void buildRoadPathRejectsWaterWithoutMutatingOrCharging() {
        long balanceBefore = model.getEconomy().getBalance();

        ActionResult result = service.buildRoadPath(List.of(new GridPoint(2, 2)));

        assertFalse(result.success());
        assertTrue(result.message().contains("water"));
        assertInstanceOf(WaterTile.class, map.getTile(2, 2));
        assertEquals(balanceBefore, model.getEconomy().getBalance());
    }

    @Test
    void buildRoadPathRejectsUnaffordablePathWithoutMutating() {
        model.getEconomy().setBalance(50L);

        ActionResult result = service.buildRoadPath(List.of(new GridPoint(1, 1)));

        assertFalse(result.success());
        assertTrue(result.message().contains("Not enough money"));
        assertInstanceOf(GrassTile.class, map.getTile(1, 1));
        assertEquals(50L, model.getEconomy().getBalance());
    }

    @Test
    void buildRoadPathPlacesRoadsAndChargesPerTile() {
        long balanceBefore = model.getEconomy().getBalance();

        ActionResult result = service.buildRoadPath(List.of(
            new GridPoint(0, 0),
            new GridPoint(1, 0),
            new GridPoint(2, 0)
        ));

        assertTrue(result.success());
        assertInstanceOf(RoadTile.class, map.getTile(0, 0));
        assertInstanceOf(RoadTile.class, map.getTile(1, 0));
        assertInstanceOf(RoadTile.class, map.getTile(2, 0));
        assertEquals(300L, balanceBefore - model.getEconomy().getBalance());
    }

    @Test
    void removeRoadDelegatesToModelAndRestoresGrass() {
        map.addRoadByCoordinates(1, 1);

        ActionResult result = service.removeRoad(1, 1);

        assertTrue(result.success());
        assertInstanceOf(GrassTile.class, map.getTile(1, 1));
    }
}
