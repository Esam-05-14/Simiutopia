package elte.games.model.core.Transport;

import elte.games.model.core.enums.CargoType; // <-- Added this!
import elte.games.model.core.enums.Direction;
import elte.games.model.core.enums.VehicleState;
import elte.games.model.core.map.Map;
import elte.games.model.core.map.RoadTile;
import elte.games.model.core.map.Tile;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

public abstract class Vehicle {
    public int currentX;
    public int currentY;
    public int targetX;
    public int targetY;
    public float progress;
    public float speed = 2.5f; // AAA Speed Calibration

    protected Direction currentHeading;
    protected VehicleState state;
    private final Random random = new Random();

    public Vehicle(int startX, int startY) {
        this.currentX = startX;
        this.currentY = startY;
        this.targetX = startX;
        this.targetY = startY;
        this.progress = 0f;
        this.currentHeading = Direction.SOUTH;
        this.state = VehicleState.IDLE;
    }

    // --- FIX: Restored your teammate's method so Bus, Truck, and Van can override it! ---
    public abstract boolean canCarry(CargoType type);

    public void update(float delta, Map map) {
        if (map == null) return;
        if (state == VehicleState.WAITING) return;

        // 1. If we are perfectly centered on a tile, figure out where to go next!
        if (currentX == targetX && currentY == targetY) {
            if (map.hasStopAt(currentX, currentY)) {
                state = VehicleState.WAITING;
                return;
            }
            pickNextDestination(map);
        }

        // 2. If we have a destination, drive towards it smoothly!
        if (currentX != targetX || currentY != targetY) {
            state = VehicleState.MOVING;
            progress += speed * delta;

            // We reached the next tile!
            if (progress >= 1.0f) {
                currentX = targetX;
                currentY = targetY;
                progress = 0f;

                if (map.hasStopAt(currentX, currentY)) {
                    state = VehicleState.WAITING;
                    return;
                }

                // Instantly pick the next tile so movement doesn't stutter!
                pickNextDestination(map);
            }
        } else {
            state = VehicleState.IDLE;
        }
    }

    private void pickNextDestination(Map map) {
        Tile currentTile = map.getTile(currentX, currentY);

        // AAA SAFETY: If the player bulldozed the road under the truck, stop moving!
        if (!(currentTile instanceof RoadTile)) return;

        RoadTile road = (RoadTile) currentTile;
        Set<Direction> connections = road.getConnections();

        if (connections.isEmpty()) return; // Dead end!

        // --- AAA SMART ROUTING LOGIC ---
        Direction cameFrom = getOppositeDirection(currentHeading);
        List<Direction> possibleTurns = new ArrayList<>();

        for (Direction dir : connections) {
            // Only allow a U-Turn if it's literally a dead-end street
            if (dir != cameFrom || connections.size() == 1) {
                possibleTurns.add(dir);
            }
        }

        // Pick a random valid turn at the intersection!
        if (!possibleTurns.isEmpty()) {
            Direction nextTurn = possibleTurns.get(random.nextInt(possibleTurns.size()));
            currentHeading = nextTurn;

            // Set the exact physical target coordinate
            if (nextTurn == Direction.NORTH) targetY++;
            else if (nextTurn == Direction.SOUTH) targetY--;
            else if (nextTurn == Direction.EAST) targetX++;
            else if (nextTurn == Direction.WEST) targetX--;
        }
    }

    private Direction getOppositeDirection(Direction dir) {
        if (dir == Direction.NORTH) return Direction.SOUTH;
        if (dir == Direction.SOUTH) return Direction.NORTH;
        if (dir == Direction.EAST) return Direction.WEST;
        if (dir == Direction.WEST) return Direction.EAST;
        return Direction.SOUTH;
    }

    public Direction getCurrentHeading() {
        return currentHeading;
    }
}
