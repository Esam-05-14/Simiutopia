package elte.games.model.core;

import elte.games.model.core.Economy.EconomyManager;
import elte.games.model.core.enums.CargoType;
import elte.games.model.core.enums.TransactionType;
import elte.games.model.core.enums.TruckType;
import elte.games.model.core.map.*;
import elte.games.model.core.Transport.Vehicle;
import elte.games.model.core.Transport.Truck;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameModel {
    // 1. The Game Board
    private Map map;

    // 2. The In-Game Clock
    private final GameTime time;

    // 3. Environmental Systems
    private final ForestGrowthSystem forestSystem;

    // 4. The Transport Network
    private final List<Vehicle> vehicles;
    private List<elte.games.model.core.Transport.Route> allRoutes = new ArrayList<>();
    private EconomyManager economy;

    public GameModel() {
        this.time = new GameTime();
        this.forestSystem = new ForestGrowthSystem();
        this.vehicles = new ArrayList<>();
        this.economy = new EconomyManager(500000L, -50000L);
        // Generate the Map
        MapGenerator generator = new MapGenerator(12345L, "simplex");
        this.map = generator.generate(80, 60);

        // Add a starting test truck (from Mohanned's branch)
        //this.vehicles.add(new Truck(40, 30, TruckType.PAPER_TRUCK, CargoType.PROCESSED_PAPER));
    }

    public void update(float scaledDelta) {
        // 1. Advance the game time
        boolean isNewDay = time.advanceTime(scaledDelta);

        // 2. Handle Daily Events (Forest growth, Economy, etc.)
        if (isNewDay) {
            forestSystem.update(this.map);
            System.out.println("New day! " + time.getFormattedDate());
            long totalMaintenance = 500L; // Hardcoded placeholder until vehicles are added

            // Deduct the expense. The method returns false if bankruptcy is reached!
            boolean isSolvent = economy.deductExpense(totalMaintenance, TransactionType.MAINTENANCE);

            if (!isSolvent) {
                System.out.println("BANKRUPTCY TRIGGERED!");
                // TODO: Tell the HUD to show the Game Over screen
            }
        }

        // 3. Move the vehicles continuously every frame
        for (Vehicle v : vehicles) {
            v.update(scaledDelta, this.map);
        }

        for (Facility facility : map.getFacilities()) {
            facility.update(scaledDelta);
        }
    }
    public void addRoute(elte.games.model.core.Transport.Route route) {
        allRoutes.add(route);
    }

    public List<elte.games.model.core.Transport.Route> getAllRoutes() {
        return allRoutes;
    }

    public boolean isRouteNameTaken(String name) {
        for (elte.games.model.core.Transport.Route r : allRoutes) {
            if (r.getName().equalsIgnoreCase(name.trim())) {
                return true;
            }
        }
        return false;
    }

    // --- GETTERS ---
    public Map getMap() { return map; }
    public GameTime getTime() { return time; }
    public EconomyManager getEconomy() {return economy;}
    public List<Vehicle> getVehicles() { return vehicles; }
    public List<Vehicle> getVehiclesView() { return Collections.unmodifiableList(vehicles); }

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
