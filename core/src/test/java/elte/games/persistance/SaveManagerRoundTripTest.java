package elte.games.persistance;

import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import elte.games.enums.CargoType;
import elte.games.enums.TransactionType;
import elte.games.enums.TruckType;
import elte.games.enums.VanType;
import elte.games.model.core.Economy.Transaction;
import elte.games.model.core.GameModel;
import elte.games.model.core.Transport.Bus;
import elte.games.model.core.Transport.Route;
import elte.games.model.core.Transport.Stop;
import elte.games.model.core.Transport.Truck;
import elte.games.model.core.Transport.Van;
import elte.games.model.core.Transport.Vehicle;
import elte.games.model.core.map.GrassTile;
import elte.games.model.core.map.Map;
import elte.games.model.core.map.RoadTile;
import elte.games.model.core.map.Tile;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SaveManagerRoundTripTest {

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUpGdxFiles() {
        Gdx.files = new TempLocalFiles(tempDir);
    }

    @AfterEach
    void clearGdxFiles() {
        Gdx.files = null;
    }

    @Test
    void loadRestoresTruckCargoAmount() {
        GameModel model = controlledModel();
        Truck truck = new Truck(1, 1, TruckType.PAPER_TRUCK, CargoType.TIN_PAPER);
        truck.cheatFillCargo();
        model.addVehicle(truck);

        GameModel loaded = saveAndLoad(model, "truck-cargo");

        assertNotNull(loaded);
        assertEquals(1, loaded.getVehicles().size());
        Truck loadedTruck = assertTruck(loaded.getVehicles().get(0));
        assertEquals(50, loadedTruck.getCurrentCargoAmt());
        assertEquals(TruckType.PAPER_TRUCK, loadedTruck.getTruckType());
        assertEquals(CargoType.TIN_PAPER, loadedTruck.getAllowedCargo());
    }

    @Test
    void loadRestoresSavedRoutesAndVehicleAssignments() {
        GameModel model = controlledModel();
        Stop stopA = new Stop(10, 1, 1, "Depot A", "Factory A");
        Stop stopB = new Stop(20, 3, 1, "Depot B", "Factory B");
        model.getMap().setStops(new ArrayList<>(List.of(stopA, stopB)));

        Route route = new Route("Cargo Loop");
        route.addStop(stopA);
        route.addStop(stopB);
        model.addRoute(route);

        Truck truck = new Truck(1, 1, TruckType.PAPER_TRUCK, CargoType.TIN_PAPER);
        truck.setRoute(route);
        truck.currentStopIndex = 1;
        model.addVehicle(truck);

        GameModel loaded = saveAndLoad(model, "routes-and-assignments");

        assertNotNull(loaded);
        assertEquals(2, loaded.getMap().getStops().size());
        assertEquals(List.of(10, 20), loaded.getMap().getStops().stream().map(Stop::getId).toList());

        assertEquals(1, loaded.getAllRoutes().size());
        Route loadedRoute = loaded.getAllRoutes().get(0);
        assertEquals("Cargo Loop", loadedRoute.getName());
        assertEquals(2, loadedRoute.getStopCount());
        assertEquals(10, loadedRoute.getStop(0).getId());
        assertEquals(20, loadedRoute.getStop(1).getId());

        assertEquals(1, loaded.getVehicles().size());
        Truck loadedTruck = assertTruck(loaded.getVehicles().get(0));
        assertNotNull(loadedTruck.getRoute());
        assertEquals("Cargo Loop", loadedTruck.getRoute().getName());
        assertEquals(2, loadedTruck.getRoute().getStopCount());
        assertEquals(1, loadedTruck.getCurrentStopIndex());
        assertEquals(10, loadedTruck.getRoute().getStop(0).getId());
        assertEquals(20, loadedTruck.getRoute().getStop(1).getId());
    }

    @Test
    void loadRestoresEconomyTransactionHistory() {
        GameModel model = controlledModel();
        model.getEconomy().deductExpense(123L, TransactionType.ROAD_COST);
        model.getEconomy().addIncome(1000L, TransactionType.CARGO_DELIVERY);

        GameModel loaded = saveAndLoad(model, "economy-history");

        assertNotNull(loaded);
        List<Transaction> history = loaded.getEconomy().getTxHistory();
        assertEquals(2, history.size());

        assertEquals(-123L, history.get(0).getAmount());
        assertEquals(TransactionType.ROAD_COST, history.get(0).getType());
        assertEquals("Expense: ROAD_COST", history.get(0).getDescription());

        assertEquals(850L, history.get(1).getAmount());
        assertEquals(TransactionType.CARGO_DELIVERY, history.get(1).getType());
        assertTrue(history.get(1).getDescription().contains("Net Income: CARGO_DELIVERY"));
    }

    @Test
    void loadRestoresVehicleLevels() {
        GameModel model = controlledModel();

        Truck truck = new Truck(1, 1, TruckType.PAPER_TRUCK, CargoType.TIN_PAPER);
        truck.setVehicleLevel(Vehicle.LEVEL_2);
        model.addVehicle(truck);

        Van van = new Van(2, 1, VanType.WOOD_VAN, CargoType.WOOD);
        van.setVehicleLevel(Vehicle.LEVEL_1);
        model.addVehicle(van);

        Bus bus = new Bus(3, 1);
        bus.setVehicleLevel(Vehicle.LEVEL_2);
        model.addVehicle(bus);

        GameModel loaded = saveAndLoad(model, "vehicle-levels");

        assertNotNull(loaded);
        assertEquals(3, loaded.getVehicles().size());
        assertEquals(Vehicle.LEVEL_2, assertTruck(loaded.getVehicles().get(0)).getVehicleLevel());
        assertEquals(Vehicle.LEVEL_1, assertVan(loaded.getVehicles().get(1)).getVehicleLevel());
        assertEquals(Vehicle.LEVEL_2, assertBus(loaded.getVehicles().get(2)).getVehicleLevel());
    }

    private GameModel saveAndLoad(GameModel model, String saveName) {
        SaveManager saveManager = new SaveManager();
        saveManager.saveGame(model, saveName);
        return saveManager.loadGame(saveName);
    }

    private GameModel controlledModel() {
        GameModel model = new GameModel();
        model.clearAllVehicles();
        model.clearAllRoutes();
        model.setMap(controlledMap());
        return model;
    }

    private Map controlledMap() {
        Map map = new Map();
        map.setWidth(5);
        map.setHeight(5);

        Tile[][] tiles = new Tile[5][5];
        for (int y = 0; y < 5; y++) {
            for (int x = 0; x < 5; x++) {
                tiles[y][x] = new GrassTile(x, y);
            }
        }
        tiles[1][1] = new RoadTile(1, 1);
        tiles[1][2] = new RoadTile(2, 1);
        tiles[1][3] = new RoadTile(3, 1);

        map.setTiles(tiles);
        map.setCities(new ArrayList<>());
        map.setFacilities(new ArrayList<>());
        map.setStops(new ArrayList<>());
        map.setRoads(new ArrayList<>());
        map.updateAllRoadConnections();
        return map;
    }

    private Truck assertTruck(Vehicle vehicle) {
        assertInstanceOf(Truck.class, vehicle);
        return (Truck) vehicle;
    }

    private Van assertVan(Vehicle vehicle) {
        assertInstanceOf(Van.class, vehicle);
        return (Van) vehicle;
    }

    private Bus assertBus(Vehicle vehicle) {
        assertInstanceOf(Bus.class, vehicle);
        return (Bus) vehicle;
    }

    private static final class TempLocalFiles implements Files {
        private final Path root;

        private TempLocalFiles(Path root) {
            this.root = root;
        }

        @Override
        public FileHandle getFileHandle(String path, FileType type) {
            if (type == FileType.Absolute) {
                return new FileHandle(new File(path));
            }
            return local(path);
        }

        @Override
        public FileHandle classpath(String path) {
            return local(path);
        }

        @Override
        public FileHandle internal(String path) {
            return local(path);
        }

        @Override
        public FileHandle external(String path) {
            return local(path);
        }

        @Override
        public FileHandle absolute(String path) {
            return new FileHandle(new File(path));
        }

        @Override
        public FileHandle local(String path) {
            return new FileHandle(root.resolve(path).normalize().toFile());
        }

        @Override
        public String getExternalStoragePath() {
            return root.toString();
        }

        @Override
        public boolean isExternalStorageAvailable() {
            return true;
        }

        @Override
        public String getLocalStoragePath() {
            return root.toString();
        }

        @Override
        public boolean isLocalStorageAvailable() {
            return true;
        }
    }
}
