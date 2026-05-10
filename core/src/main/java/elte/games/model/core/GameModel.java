package elte.games.model.core;

import elte.games.model.core.Economy.EconomyManager;
import elte.games.enums.TransactionType;
import elte.games.model.core.Transport.Route;
import elte.games.model.core.map.*;
import elte.games.model.core.Transport.Vehicle;
import elte.games.model.core.Transport.Truck;
import elte.games.util.DebugLog;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameModel {
    // 1. The Game Board
    private Map map;
    private  long vehicleMaintenance;
    private final long dailyMaintenance=500;
    private long totalDailyMaintenance;
    private boolean gameOver = false;
    // 2. The In-Game Clock
    private final GameTime time;

    // 3. Environmental Systems
    private final ForestGrowthSystem forestSystem;

    // 4. The Transport Network
    private final List<Vehicle> vehicles;
    private final List<Route> allRoutes = new ArrayList<>();
    private EconomyManager economy;

    public long getStartingBalance() {
        return startingBalance;
    }

    private long startingBalance=500000L;

    public long getThreshold() {
        return threshold;
    }

    private long threshold=-50000L;
    public final long MAP_SEED;
    private String gameName;

    public GameModel() {
        // Generate a random seed, then pass it to the main constructor below!
        this(10000L + (long)(Math.random() * 90000L));
    }

    public GameModel(long seed) {
        this.MAP_SEED = seed;
        this.time = new GameTime();
        this.forestSystem = new ForestGrowthSystem();
        this.vehicles = new ArrayList<>();
        this.economy = new EconomyManager(startingBalance, threshold);

        // Generate the Map
        MapGenerator generator = new MapGenerator(MAP_SEED, "simplex");
        this.map = generator.generate(80, 60);

        // Add a starting test truck (from Mohanned's branch)
        //this.vehicles.add(new Truck(40, 30, TruckType.PAPER_TRUCK, CargoType.PROCESSED_PAPER));
    }
    public long getTotalDailyMaintenance(){
        return totalDailyMaintenance;
    }
    public void setEconomy(EconomyManager economy) {
        this.economy = economy;
    }

    public void setMap(Map map){
        this.map = map;
    }
    public void setGameName(String gameName) {
        this.gameName = gameName;
    }

    public String getGameName() {
        return gameName;
    }

    public void update(float scaledDelta) {
        // 1. Advance the game time
        boolean isNewDay = time.advanceTime(scaledDelta);
        vehicleMaintenance = 50*vehicles.size();
        totalDailyMaintenance=vehicleMaintenance+dailyMaintenance;
        // 2. Handle Daily Events (Forest growth, Economy, etc.)
        if (isNewDay) {
            forestSystem.update(this.map);
            DebugLog.debug("New day! " + time.getFormattedDate());


            // Deduct the expense. The method returns false if bankruptcy is reached!
            boolean isSolvent = economy.deductExpense(totalDailyMaintenance, TransactionType.MAINTENANCE);

            if (!isSolvent) {
                DebugLog.debug("BANKRUPTCY TRIGGERED!");
                gameOver = true;
                // TODO: Tell the HUD to show the Game Over screen
            }
        }

        // 3. Move the vehicles continuously every frame
        for (Vehicle v : vehicles) {
            v.update(scaledDelta, this);
        }
        for (City city : map.getCities()) {
            city.update(scaledDelta);
        }
        for (Facility facility : map.getFacilities()) {
            facility.update(scaledDelta);
        }
    }

    // --- GETTERS ---
    public Map getMap() { return map; }
    public GameTime getTime() { return time; }
    public boolean isGameOver() { return gameOver; }
    public EconomyManager getEconomy() {return economy;}
    public List<Vehicle> getVehicles() { return vehicles; }
    public List<Vehicle> getVehiclesView() { return Collections.unmodifiableList(vehicles); }
    // Add these near your getters!
    public void clearAllVehicles() {
        this.vehicles.clear(); // Use whatever your private List<Vehicle> is named
    }
    public void clearAllRoutes() {
        this.allRoutes.clear(); // Use whatever your private List<Route> is named
    }



    public Map.StopPlacementResult placeStopAt(int x, int y) {
        return map.tryPlaceStop(x, y);
    }

    public void buildRoadPath(List<Vector2> path) {
        if (path == null) return;

        for (Vector2 p : path) {
            map.addRoadByCoordinates((int) p.x, (int) p.y);
        }
        map.updateAllRoadConnections();
    }

    public void removeRoadAt(int x, int y) {
        map.removeRoadByCoordinates(x, y);
        map.updateAllRoadConnections();
    }
    public void removeForestAt(int x, int y){
        if(map.getTile(x,y) instanceof ForestTile){
        map.setTile(x,y,new GrassTile(x,y));}
    }
    public void addRoute(Route route) {
        if (route != null) {
            allRoutes.add(route);
        }
    }

    public List<Route> getAllRoutes() {
        return Collections.unmodifiableList(allRoutes);
    }

    public boolean isRouteNameTaken(String name) {
        for (Route r : allRoutes) {
            if (r.getName().equals(name)) {
                return true;
            }
        }
        return false;
    }

    public void addVehicle(Vehicle vehicle) {
        if (vehicle != null) {
            vehicles.add(vehicle);
        }
    }

    public boolean hasVehicleAt(int x, int y) {
        for (Vehicle v : vehicles) {
            if (Math.round(v.targetX) == x && Math.round(v.targetY) == y) {
                return true;
            }
        }
        return false;
    }
}
