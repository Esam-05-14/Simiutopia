package elte.games.model.core.Transport;

import elte.games.enums.CargoType;

import java.util.List;

public class Stop {
    private int id;
    private java.util.Map<CargoType, Integer> waitingCargo;
    private int waitingPassengers;
    private List<Route> linkedRoutes;
    private int gridX;
    private int gridY;
    private String displayName;
    private String nearbyTargetName;

    public Stop() {}

    public Stop(int id, int gridX, int gridY, String displayName, String nearbyTargetName) {
        this.id = id;
        this.gridX = gridX;
        this.gridY = gridY;
        this.displayName = displayName;
        this.nearbyTargetName = nearbyTargetName;
    }

    public void loadCargo(Vehicle v) { /*stop to vehicle */ }
    public void unloadCargo(Vehicle v) { /*vehicle to stop */ }
    public int getWaiting() { return waitingPassengers; }
    public int getId() { return id; }
    public int getGridX() { return gridX; }
    public int getGridY() { return gridY; }
    public String getDisplayName() { return displayName; }
    public String getNearbyTargetName() { return nearbyTargetName; }
    public void setId(int id) { this.id = id; }
    public void setGridX(int gridX) { this.gridX = gridX; }
    public void setGridY(int gridY) { this.gridY = gridY; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public void setNearbyTargetName(String nearbyTargetName) { this.nearbyTargetName = nearbyTargetName; }

    public int getWaitingPassengers() {
        return waitingPassengers;
    }
}
