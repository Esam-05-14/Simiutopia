package elte.games.model.core;

import elte.games.model.core.map.Map;
import elte.games.model.core.map.MapGenerator;
import elte.games.model.core.map.ForestGrowthSystem;
import elte.games.model.core.Transport.Vehicle;
import elte.games.model.core.Transport.Truck;

import java.util.ArrayList;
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
    // private EconomyManager economy;

    public GameModel() {
        this.time = new GameTime();
        this.forestSystem = new ForestGrowthSystem();
        this.vehicles = new ArrayList<>();

        // Generate the Map
        MapGenerator generator = new MapGenerator(12345L, "simplex");
        this.map = generator.generate(80, 60);

        // Add a starting test truck (from Mohanned's branch)
        this.vehicles.add(new Truck(40, 30));
    }

    public void update(float scaledDelta) {
        // 1. Advance the game time
        boolean isNewDay = time.advanceTime(scaledDelta);
        
        // 2. Handle Daily Events (Forest growth, Economy, etc.)
        if (isNewDay) {
            forestSystem.update(this.map);
            System.out.println("New day! " + time.getFormattedDate());
            // TODO: economy.update();
        }

        // 3. Move the vehicles continuously every frame
        for (Vehicle v : vehicles) {
            v.update(scaledDelta, this.map);
        }
    }

    // --- GETTERS ---
    public Map getMap() { return map; }
    public GameTime getTime() { return time; }
    public List<Vehicle> getVehicles() { return vehicles; }
}