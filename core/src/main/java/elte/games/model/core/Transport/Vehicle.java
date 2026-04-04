package elte.games.model.core.Transport;

import com.badlogic.gdx.math.Vector2;
import elte.games.model.core.enums.CargoType; // <-- Added this!
import elte.games.model.core.enums.Direction;
import elte.games.model.core.enums.VehicleState;
import elte.games.model.core.map.*;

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

    protected float waitTimer = 0f;
    protected final float MAX_WAIT_TIME = 2.0f;

    protected Route route;
    protected int currentStopIndex = 0;
    protected List<Vector2> activePath = new ArrayList<>();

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
    public abstract boolean isFacilityRelated(Facility facility);
    public abstract void interactWithFacility(Facility facility);

    public void update(float delta, Map map) {
        if (map == null) return;
        if (state == VehicleState.FROZEN || state == VehicleState.MAINTENANCE) return;
        if (state == VehicleState.LOADING || state == VehicleState.WAITING) {
            waitTimer += delta;
            if (waitTimer >= MAX_WAIT_TIME) {
                // Done loading! Drive away.
                waitTimer = 0f;
                state = VehicleState.MOVING;
                pickNextDestination(map);
            }
            return;
        }// Don't process movement while parked!

        // 1. If we are perfectly centered on a tile, figure out where to go next!
        if (currentX == targetX && currentY == targetY) {
            checkStopAndLoad(map);
            if (state != VehicleState.LOADING) {
                pickNextDestination(map);
            }
        }

        // 2. If we have a destination, drive towards it smoothly!
        if (state == VehicleState.MOVING) {
            progress += speed * delta;

            if (progress >= 1.0f) {
                currentX = targetX;
                currentY = targetY;
                progress = 0f;

                checkStopAndLoad(map);
                if (state != VehicleState.LOADING) {
                    pickNextDestination(map);
                }
            }
        } else if (state == VehicleState.IDLE) {
            pickNextDestination(map); // Kickstart movement if idle
        }
//        if (currentX != targetX || currentY != targetY) {
//            state = VehicleState.MOVING;
//            progress += speed * delta;
//
//            // We reached the next tile!
//            if (progress >= 1.0f) {
//                currentX = targetX;
//                currentY = targetY;
//                progress = 0f;
//
//                if (map.hasStopAt(currentX, currentY)) {
//                    state = VehicleState.WAITING;
//                    return;
//                }
//
//                // Instantly pick the next tile so movement doesn't stutter!
//                pickNextDestination(map);
//            }
//        } else {
//            state = VehicleState.IDLE;
//        }
    }

//    private void checkFacilityStop(Map map) {
//        // NOTE: Make sure your Map class has a getFacilityAt(x, y) method!
//        Facility facility = map.getFacilityAt(currentX, currentY);
//
//        if (facility != null && isFacilityRelated(facility)) {
//            state = VehicleState.LOADING; // Freeze the vehicle!
//            interactWithFacility(facility); // Exchange the goods!
//        }
//    }
private boolean checkStopAndLoad(Map map) {
    // 1. Is there a physical Stop sign on this exact road tile?
    if (!map.hasStopAt(currentX, currentY)) {
        return false; // Keep driving!
    }
    System.out.println("\n--- TRUCK AT (" + currentX + ", " + currentY + ") ---");
    System.out.println("1. STOP FOUND! Rolling down the window to check neighbors...");

    // 2. We hit a stop! Look at the 4 adjacent tiles for a Facility.
    int[][] directions = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};

    for (int[] dir : directions) {
        int checkX = currentX + dir[0];
        int checkY = currentY + dir[1];

        if (!map.isInBounds(checkX, checkY)) continue;

        Tile neighborTile = map.getTile(checkX, checkY);
        System.out.println("  -> Looking at neighbor (" + checkX + ", " + checkY + "): It is a " + neighborTile.getClass().getSimpleName());
        // 3. Did we find a facility tile?
        if (neighborTile instanceof FacilityTile) {
            Facility facility = ((FacilityTile) neighborTile).getFacility();
            System.out.println("  -> FACILITY TILE SPOTTED! Belongs to: " + facility.getName());

            System.out.println("  -> Asking Truck if it cares about this facility...");
            if (isFacilityRelated(facility)) {
                System.out.println("  -> SUCCESS! Truck is hitting the brakes to load/unload!");
                state = VehicleState.LOADING;
                interactWithFacility(facility);
                // tell the gps tp target the next stop
//                if (route != null) {
//                    currentStopIndex++;
//                    activePath.clear(); // Clear the old path so it calculates a new one!
//                }
                return true;
            } else {
                System.out.println("  -> FAILED: Truck says this facility is irrelevant.");
            }
        }
    }

    System.out.println("-> Leaving stop. No related facility found adjacent to this stop.");
    System.out.println("-----------------------------------\n");
    return false;
}
 //old logic with no routing implementation
    private void pickNextDestination(Map map) {
        state = VehicleState.MOVING;
        Tile currentTile = map.getTile(currentX, currentY);

        // AAA SAFETY: If the player bulldozed the road under the truck, stop moving!
        if (!(currentTile instanceof RoadTile)) {
            state = VehicleState.IDLE;
            return;
        }

        RoadTile road = (RoadTile) currentTile;
        Set<Direction> connections = road.getConnections();

        if (connections.isEmpty()) {
            state = VehicleState.IDLE;
            return; // Dead end!
        }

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
//private void pickNextDestination(Map map) {
//    state = VehicleState.MOVING;
//
//    // 1. If we don't have a route, just idle! (We are waiting for the player to assign one)
//    if (route == null || route.getStopCount() == 0) {
//        state = VehicleState.IDLE;
//        return;
//    }
//
//    // 2. If our GPS path is empty, calculate a path to the target stop!
//    if (activePath == null || activePath.isEmpty()) {
//        Stop targetStop = route.getStop(currentStopIndex);
//        if (currentX == targetStop.getGridX() && currentY == targetStop.getGridY()) {
//            currentStopIndex++; // Cross it off the list!
//            targetStop = route.getStop(currentStopIndex); // Look at the next stop
//            System.out.println("[GPS] Arrived at destination! Routing to next stop: " + targetStop.getDisplayName());
//        }
//
//        activePath = RoadPathfinder.findPath(map, currentX, currentY, targetStop.getGridX(), targetStop.getGridY());
//
//        if (activePath == null || activePath.isEmpty()) {
//            System.out.println("GPS ERROR: No valid road to the next stop!");
//            state = VehicleState.IDLE;
//            return;
//        }
//    }
//
//    // 3. If it's STILL empty, the road must be broken/deleted!
//
//
//    // 4. Pop the next tile off the route!
//    Vector2 nextStep = activePath.remove(0);
//    targetX = (int) nextStep.x;
//    targetY = (int) nextStep.y;
//
//    // 5. Calculate visual heading
//    if (targetY > currentY) currentHeading = Direction.NORTH;
//    else if (targetY < currentY) currentHeading = Direction.SOUTH;
//    else if (targetX > currentX) currentHeading = Direction.EAST;
//    else if (targetX < currentX) currentHeading = Direction.WEST;
//}
    public Direction getCurrentHeading() {
        return currentHeading;
    }

    public void setRoute(Route route) {
        this.route = route;
        this.currentStopIndex = 0;
        this.activePath.clear();
    }
}
