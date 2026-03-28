package elte.games.model.core.Transport;

import elte.games.model.core.enums.CargoType;
import elte.games.model.core.enums.Direction;
import elte.games.model.core.enums.VehicleState;
import elte.games.model.core.map.Map;
import elte.games.model.core.map.RoadTile;
import elte.games.model.core.map.Tile;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public abstract class Vehicle {
    protected int id;
    public float speed = 1.5f;
    protected float price;
    protected int capacity;
    protected float maintenanceCost;

    public float currentX, currentY;
    public float targetX, targetY;
    public float progress;

    protected Route currentRoute;
    protected int routeIndex;
    protected VehicleState state;
    protected int health;
    protected float age;

    // FIX: Keep track of where the truck is looking!
    private Direction currentHeading = Direction.EAST;

    public Direction getCurrentHeading() { return currentHeading; }

    public abstract boolean canCarry(CargoType type);

    public void update(float delta, Map map) {
        if (currentX != targetX || currentY != targetY) {
            progress += speed * delta;

            if (progress >= 1.0f) {
                currentX = targetX;
                currentY = targetY;
                progress = 0f;
                pickNextTile(map);
            }
        } else {
            pickNextTile(map); // If parked, look for a road
        }
    }

    private void pickNextTile(Map map) {
        Tile currentTile = map.getTile(Math.round(currentX), Math.round(currentY));

        if (currentTile instanceof RoadTile) {
            RoadTile road = (RoadTile) currentTile;
            Set<Direction> connections = road.getConnections();

            if (connections.isEmpty()) return;

            List<Direction> available = new ArrayList<>(connections);

            if (currentHeading != null && available.size() > 1) {
                Direction backwards = getOpposite(currentHeading);
                available.remove(backwards);
            }

            Direction nextDir = available.get(0);
            currentHeading = nextDir;

            if (nextDir == Direction.NORTH) targetY -= 1;
            else if (nextDir == Direction.SOUTH) targetY += 1;
            else if (nextDir == Direction.EAST) targetX += 1;
            else if (nextDir == Direction.WEST) targetX -= 1;
        }
    }

    private Direction getOpposite(Direction dir) {
        if (dir == Direction.NORTH) return Direction.SOUTH;
        if (dir == Direction.SOUTH) return Direction.NORTH;
        if (dir == Direction.EAST) return Direction.WEST;
        if (dir == Direction.WEST) return Direction.EAST;
        return null;
    }
}
