package elte.games.model.core;

import elte.games.model.core.map.Map;
import elte.games.model.core.map.Tile;
import elte.games.model.core.map.GrassTile;
import elte.games.model.core.map.WaterTile;
import elte.games.model.core.map.ForestTile;

// Fixed the imports to correctly point to your Transport folder!
import elte.games.model.core.Transport.Vehicle;
import elte.games.model.core.Transport.Truck;

import java.util.ArrayList;
import java.util.List;

public class GameModel {
    private final Map map;
    private final GameTime time;
    private final List<Vehicle> vehicles;

    public GameModel() {
        this.time = new GameTime();
        this.map = new Map();

        this.map.setWidth(20);
        this.map.setHeight(20);

        vehicles = new ArrayList<>();
        // Spawn a test truck exactly at tile coordinates (2, 2)
        vehicles.add(new Truck(2, 2));

        generateProceduralMap();
    }

    private void generateProceduralMap() {
        int width = map.getWidth();
        int height = map.getHeight();
        Tile[][] startingTiles = new Tile[height][width];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                startingTiles[y][x] = new GrassTile(x, y);
            }
        }

        int riverX = width / 2;
        for (int y = 0; y < height; y++) {
            startingTiles[y][riverX] = new WaterTile(riverX, y, false);
            if (Math.random() > 0.5) {
                riverX += (Math.random() > 0.5 ? 1 : -1);
            }
            riverX = Math.max(0, Math.min(width - 1, riverX));
            startingTiles[y][riverX] = new WaterTile(riverX, y, false);
        }

        for (int i = 0; i < (width * height) / 3; i++) {
            int rx = (int) (Math.random() * width);
            int ry = (int) (Math.random() * height);

            if (startingTiles[ry][rx] instanceof GrassTile) {
                startingTiles[ry][rx] = new ForestTile(rx, ry);
            }
        }

        this.map.setTiles(startingTiles);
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
