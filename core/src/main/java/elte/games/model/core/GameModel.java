package elte.games.model.core;

import elte.games.model.core.map.Map;
import elte.games.model.core.map.MapGenerator;
import elte.games.model.core.Transport.Vehicle;
import elte.games.model.core.Transport.Truck;

import java.util.ArrayList;
import java.util.List;

public class GameModel {
    private Map map;
    private final GameTime time;
    private final List<Vehicle> vehicles;

    public GameModel() {
        this.time = new GameTime();

        // Mohanned's map generating
        MapGenerator generator = new MapGenerator(12345L, "simplex");
        this.map = generator.generate(80, 60);

        vehicles = new ArrayList<>();
        vehicles.add(new Truck(40, 30));
    }

    public void update(float delta) {
        for (Vehicle v : vehicles) {
            v.update(delta, this.map);
        }
    }

    public Map getMap() { return map; }
    public GameTime getTime() { return time; }
    public List<Vehicle> getVehicles() { return vehicles; }
}
