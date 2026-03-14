package elte.games.model.core.map;

import elte.games.model.core.Transport.Stop;
import elte.games.model.core.Transport.Road;
import java.util.List;

public class Map {
    private Tile[][] tiles;
    private int width;
    private int height;
    private List<City> cities;
    private List<Facility> facilities;
    private List<Stop> stops;
    private List<Road> roads;


    public Tile getTile(int x, int y) { return null; }
    public boolean isInBounds(int x, int y) { return false; }
    public List<Tile> getNeighbours(Tile t) { return null; }
    public void addRoad(Tile t) { }


    public Tile[][] getTiles() { return tiles; }
    public void setTiles(Tile[][] tiles) { this.tiles = tiles; }
    public int getWidth() { return width; }
    public void setWidth(int width) { this.width = width; }
    public int getHeight() { return height; }
    public void setHeight(int height) { this.height = height; }
    public List<City> getCities() { return cities; }
    public void setCities(List<City> cities) { this.cities = cities; }
    public List<Facility> getFacilities() { return facilities; }
    public void setFacilities(List<Facility> facilities) { this.facilities = facilities; }
    public List<Stop> getStops() { return stops; }
    public void setStops(List<Stop> stops) { this.stops = stops; }
    public List<Road> getRoads() { return roads; }
    public void setRoads(List<Road> roads) { this.roads = roads; }
}
