package elte.games.model.core.map;

import elte.games.model.core.Transport.Stop;
import elte.games.model.core.Transport.Road;

import java.util.ArrayList;
import java.util.List;

public class Map {
    private static final float DEFAULT_ROAD_SPEED_LIMIT = 1.0f;

    private Tile[][] tiles;
    private int width;
    private int height;
    private List<City> cities;
    private List<Facility> facilities;
    private List<Stop> stops;
    private List<Road> roads;

    public Tile getTile(int x, int y) {
        if (!isInBounds(x, y)) {
            return null;
        }
        return tiles[y][x];
    }

    public boolean isInBounds(int x, int y) {
        return tiles != null
            && y >= 0 && y < tiles.length
            && x >= 0 && x < tiles[y].length;
    }

    public List<Tile> getNeighbours(Tile t) {
        List<Tile> neighbours = new ArrayList<>();

        if (t == null) {
            return neighbours;
        }

        int x = t.getGridX();
        int y = t.getGridY();

        if (isInBounds(x, y - 1)) {
            neighbours.add(getTile(x, y - 1)); // up
        }
        if (isInBounds(x + 1, y)) {
            neighbours.add(getTile(x + 1, y)); // right
        }
        if (isInBounds(x, y + 1)) {
            neighbours.add(getTile(x, y + 1)); // down
        }
        if (isInBounds(x - 1, y)) {
            neighbours.add(getTile(x - 1, y)); // left
        }

        return neighbours;
    }

    public void addRoad(Tile t) {
        if (t == null) {
            return;
        }

        int x = t.getGridX();
        int y = t.getGridY();

        if (!isInBounds(x, y)) {
            return;
        }

        Tile currentTile = getTile(x, y);

        if (currentTile == null) {
            return;
        }

        if (currentTile instanceof RoadTile) {
            return;
        }

        if (!currentTile.isBuildable()) {
            return;
        }

        tiles[y][x] = new RoadTile(x, y, DEFAULT_ROAD_SPEED_LIMIT);
    }

    public Tile[][] getTiles() {
        return tiles;
    }

    public void setTiles(Tile[][] tiles) {
        this.tiles = tiles;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public List<City> getCities() {
        return cities;
    }

    public void setCities(List<City> cities) {
        this.cities = cities;
    }

    public List<Facility> getFacilities() {
        return facilities;
    }

    public void setFacilities(List<Facility> facilities) {
        this.facilities = facilities;
    }

    public List<Stop> getStops() {
        return stops;
    }

    public void setStops(List<Stop> stops) {
        this.stops = stops;
    }

    public List<Road> getRoads() {
        return roads;
    }

    public void setRoads(List<Road> roads) {
        this.roads = roads;
    }
}
