package elte.games.persistance;

import java.util.ArrayList;
import java.util.List;

public class SaveGameData {
    public long currentBalance;
    public float currentTime;
    public int currentDayTracker;
    public long mapSeed; // Crucial for regenerating the base grass/water

    // Infrastructure
    public List<SavedCoordinate> roads = new ArrayList<>();
    public List<SavedCoordinate> stops = new ArrayList<>();
    public List<SavedRoute> routes = new ArrayList<>();
    // public List<SavedBridge> bridges = new ArrayList<>(); // (If you have a BridgeType)

    // Entities
    public List<SavedForest> forests = new ArrayList<>();
    public List<SavedFacility> facilities = new ArrayList<>();



    // Using simple objects instead of complex Game entities
    public List<SavedTruck> trucks = new ArrayList<>();
    public List<SavedVan> vans = new ArrayList<>();
    public List<SavedBus> buses = new ArrayList<>();

}
