package elte.games.model.core.map;

import elte.games.model.core.enums.CargoType;
import java.util.List;
import java.util.HashMap;
import java.util.Map; // the class name "Map" is messing up calling the java Map

public abstract class Zone {
    private int id;
    private String name;
    private List<Tile> occupiedTiles;
    private java.util.Map<CargoType, Integer> demands;

    public Zone(int id, String name, List<Tile> occupiedTiles) {
        this.id = id;
        this.name = name;
        this.occupiedTiles = occupiedTiles;
        this.demands = new HashMap<>(); // Initialize the dictionary
    }

    public abstract void update(float delta);
    public List<Tile> getTiles() { return occupiedTiles; }
    public boolean hasTileAt(int x , int y){
        for (Tile t : occupiedTiles){
            if (t.getGridX() == x && t.getGridY() == y){
                return  true;
            }
        }
        return false;
    }
    public int getDemand(CargoType c) { return demands.getOrDefault(c, 0); }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public void setOccupiedTiles(List<Tile> occupiedTiles) { this.occupiedTiles = occupiedTiles; }
    public java.util.Map<CargoType, Integer> getDemands() { return demands; }
    public void setDemands(java.util.Map<CargoType, Integer> demands) { this.demands = demands; }
}
