package elte.games.model.core;


import java.util.ArrayList;
import java.util.List;

// You will need to import these once you create them in their respective packages

import elte.games.model.core.map.ForestGrowthSystem;
import elte.games.model.core.map.Map;
import elte.games.model.core.map.MapGenerator;
// import model.economy.EconomyManager;
// import model.transport.Vehicle;
// import model.transport.Route;
// import model.transport.Stop;

public class GameModel {
    // 1. The Game Board
     private Map map;

    // 2. The Money and History
//     private EconomyManager economy;

    // 3. The In-Game Clock
    private GameTime time;
    private ForestGrowthSystem forestSystem;
    // 4. The Transport Network
    // private List<Vehicle> vehicles;
    // private List<Route> routes;
    // private List<Stop> stops;

    public GameModel() {
        // We initialize all the core systems when a new game starts
        // this.economy = new EconomyManager();
        this.time = new GameTime();
        MapGenerator generator = new MapGenerator(54321L, "simplex");
        this.map = generator.generate(80, 60);
        forestSystem = new ForestGrowthSystem();
        // this.vehicles = new ArrayList<>();
        // this.routes = new ArrayList<>();
        // this.stops = new ArrayList<>();
    }

    // --- GETTERS (For the View to read data) ---
    public Map getMap()      { return map; }
    public GameTime getTime() { return time; }

    public void update(float scaledDelta) {
        // advance time
        boolean isNewDay = time.advanceTime(scaledDelta);
        if(isNewDay){
            forestSystem.update(this.map);
            System.out.println("new day! " + time.getFormattedDate());
            // update the economy
        }
        // move vehicles
    }



    /*
    public EconomyManager getEconomy() { return economy; }
    public List<Vehicle> getVehicles() { return vehicles; }
    public List<Route> getRoutes() { return routes; }
    public List<Stop> getStops() { return stops; }
    */
}
