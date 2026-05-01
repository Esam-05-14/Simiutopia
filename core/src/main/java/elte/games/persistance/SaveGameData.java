package elte.games.persistance;

import java.util.ArrayList;
import java.util.List;


public class SaveGameData {
    // 1. Economy & Time
    public long currentBalance;
    public float currentTime;
    public int currentDayTracker;
    public long mapSeed;
    public List<SavedTransaction> txHistory = new ArrayList<>();

    // 2. Infrastructure
    public List<SavedCoordinate> roads = new ArrayList<>();
    public List<SavedBridge> bridges = new ArrayList<>();
    public List<SavedStop> stops = new ArrayList<>();
    public List<SavedRoute> routes = new ArrayList<>();

    // 3. Zones & Entities
    public List<SavedForest> forests = new ArrayList<>();
    public List<SavedFacility> facilities = new ArrayList<>();
    public List<SavedCity> cities = new ArrayList<>();

    // 4. Vehicles
    public List<SavedTruck> trucks = new ArrayList<>();
    public List<SavedVan> vans = new ArrayList<>();
    public List<SavedBus> buses = new ArrayList<>();
}
