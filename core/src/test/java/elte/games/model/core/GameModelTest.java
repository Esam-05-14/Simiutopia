package elte.games.model.core;

import com.badlogic.gdx.math.Vector2;
import elte.games.enums.CargoType;
import elte.games.enums.TileType;
import elte.games.enums.TruckType;
import elte.games.model.core.Economy.EconomyManager;
import elte.games.model.core.Transport.Truck;
import elte.games.model.core.Transport.Vehicle;
import elte.games.model.core.map.ForestTile;
import elte.games.model.core.map.GrassTile;
import elte.games.model.core.map.Map;
import elte.games.model.core.map.RoadTile;
import elte.games.model.core.map.Tile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameModelTest {
    private  GameModel model;
    @BeforeEach
    void setUp() {
        model = new GameModel();
    }

    @Test
    void update() {
    }

    @Test
    void placeStopAt() {
        // TODO: to be tested
    }

    @Test
    void testUpdate_TriggersDailyMaintenance() {
        // Arrange: Check the starting balance (should be 500,000 based on constructor)
        long startingBalance = model.getEconomy().getBalance();

        // Act: Fast forward the game by exactly 1 in-game day (86400 seconds / 3600 real-sec multiplier = 24.0 delta)
        // Note: Your GameTime class uses REAL_SEC_TO_IN_GAME_SEC = 3600f,
        // so delta of 24.0f * 3600 = 86400 in-game seconds (1 day)
        model.update(24.0f);

        // Assert: The new day trigger should have fired, deducting the 500L maintenance fee
        long expectedBalance = startingBalance - 500L;
        assertEquals(expectedBalance, model.getEconomy().getBalance(),
            "GameModel should trigger daily maintenance deduction on a new day");
    }

    @Test
    void updateIncludesVehicleMaintenanceInDailyCost() {
        model.setMap(emptyMap(3, 3));
        model.addVehicle(new Truck(0, 0, TruckType.PAPER_TRUCK, CargoType.TIN_PAPER));
        model.addVehicle(new Truck(1, 0, TruckType.PAPER_TRUCK, CargoType.TIN_PAPER));
        long startingBalance = model.getEconomy().getBalance();

        model.update(24.0f);

        assertEquals(600L, model.getTotalDailyMaintenance());
        assertEquals(startingBalance - 600L, model.getEconomy().getBalance());
    }

    @Test
    void updateSetsGameOverWhenMaintenanceTriggersBankruptcy() {
        model.setMap(emptyMap(3, 3));
        model.setEconomy(new EconomyManager(-499L, -500L));

        model.update(24.0f);

        assertTrue(model.isGameOver());
        assertEquals(-999L, model.getEconomy().getBalance());
    }

    @Test
    void testBuildRoadPath_AddsRoadsToMap() {
        // Arrange: Create a path of 3 tiles
        List<Vector2> path = new ArrayList<>();
        path.add(new Vector2(20, 20));
        path.add(new Vector2(21, 20));
        path.add(new Vector2(22, 20));

        // Act
        model.buildRoadPath(path);

        // Assert: The map should now have RoadTiles at these coordinates
        assertTrue(model.getMap().getTile(20, 20) instanceof RoadTile);
        assertTrue(model.getMap().getTile(21, 20) instanceof RoadTile);
        assertTrue(model.getMap().getTile(22, 20) instanceof RoadTile);
    }

    @Test
    void removeRoadAt() {
        model.getMap().setTile(10,20,new RoadTile(10,20));
        assertEquals(TileType.ROAD , model.getMap().getTile(10,20).getType());
        model.removeRoadAt(10,20);
        assertEquals(TileType.GRASS , model.getMap().getTile(10,20).getType());
    }

    @Test
    void removeForestAt() {
        model.getMap().setTile(10,20,new ForestTile(10,20));
        assertEquals(TileType.FOREST , model.getMap().getTile(10,20).getType());
        model.removeForestAt(10,20);
        assertEquals(TileType.GRASS , model.getMap().getTile(10,20).getType());

    }

    @Test
    void addVehicle_Valid() {
        Vehicle v = new Truck(10,10, TruckType.PAPER_TRUCK , CargoType.TIN_PAPER);
        assertEquals(0, model.getVehicles().size());
        model.addVehicle(v);
        assertEquals(1, model.getVehicles().size());

    }
    @Test
    void hasVehicleAt_NotValid() {
        Vehicle v = new Truck(10,10, TruckType.PAPER_TRUCK , CargoType.TIN_PAPER);
        model.addVehicle(v);
        assertFalse(model.hasVehicleAt(100,10));
    }

    @Test
    void hasVehicleAt() {
        Vehicle v = new Truck(10,10, TruckType.PAPER_TRUCK , CargoType.TIN_PAPER);
        model.addVehicle(v);
        assertTrue(model.hasVehicleAt(10,10));
    }

    private Map emptyMap(int width, int height) {
        Map map = new Map();
        map.setWidth(width);
        map.setHeight(height);

        Tile[][] tiles = new Tile[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                tiles[y][x] = new GrassTile(x, y);
            }
        }

        map.setTiles(tiles);
        map.setCities(new ArrayList<>());
        map.setFacilities(new ArrayList<>());
        map.setStops(new ArrayList<>());
        return map;
    }
}
