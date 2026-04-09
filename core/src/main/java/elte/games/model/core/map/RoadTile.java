package elte.games.model.core.map;

import elte.games.model.core.enums.Direction;
import elte.games.model.core.enums.TileType;
import java.util.HashSet;
import java.util.Set;

public class RoadTile extends Tile {
    private float speedLimit;
    private boolean isConnected;
    private Set<Direction> connections;

    public RoadTile(int gridX, int gridY, float speedLimit) {
        super(gridX, gridY, TileType.ROAD);
        this.speedLimit = speedLimit;
        this.isConnected = false;
        this.connections = new HashSet<>();
    }

    public RoadTile(int gridX, int gridY) {
        this(gridX, gridY, 50.0f); // Defaults the speed limit to 50!
    }

    @Override public boolean isBuildable() { return false; }
    @Override public int getBuildCost() { return 0; }

    public float getSpeedLimit() { return speedLimit; }
    public void setSpeedLimit(float speedLimit) { this.speedLimit = speedLimit; }
    public boolean isConnected() { return isConnected; }
    public void setConnected(boolean isConnected) { this.isConnected = isConnected; }
    public Set<Direction> getConnections() { return connections; }
    public void setConnections(Set<Direction> connections) { this.connections = connections; }

    public void addConnection(Direction dir) {
        this.connections.add(dir);
    }

    public void removeConnection(Direction dir) {
        this.connections.remove(dir);
    }
}
