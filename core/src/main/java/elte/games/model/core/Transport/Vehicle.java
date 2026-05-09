package elte.games.model.core.Transport;

import com.badlogic.gdx.math.Vector2;
import elte.games.enums.CargoType;
import elte.games.enums.Direction;
import elte.games.enums.VehicleState;
import elte.games.model.core.GameModel;
import elte.games.model.core.map.City;
import elte.games.model.core.map.CityTile;
import elte.games.model.core.map.Facility;
import elte.games.model.core.map.FacilityTile;
import elte.games.model.core.map.Map;
import elte.games.model.core.map.Tile;
import elte.games.util.DebugLog;

import java.util.ArrayList;
import java.util.List;

public abstract class Vehicle {
    public static final String LEVEL_1 = "Level 1";
    public static final String LEVEL_2 = "Level 2";

    private static final float TURN_SLOWDOWN_LOOKAHEAD_GRID = 0.95f;
    private static final float ACCELERATION_GRID_PER_SECOND = 4.0f;
    private static final float BRAKING_GRID_PER_SECOND = 7.0f;
    private static final float EPSILON = 0.0001f;

    public int currentX;
    public int currentY;
    public int targetX;
    public int targetY;
    private int previousX;
    private int previousY;
    public float progress;
    public float speed = 2.5f; // grid units per second at full road speed
    private float movementSpeedScale;
    private float currentSpeed;
    private float targetSpeed;
    private String vehicleLevel = LEVEL_1;

    protected Direction currentHeading;
    protected VehicleState state;

    protected float waitTimer = 0f;
    protected final float MAX_WAIT_TIME = 2.0f;

    protected Route route;
    public int currentStopIndex = 0;
    protected List<Vector2> activePath = new ArrayList<>();

    private VehicleMovementPath movementPath;
    private int nextMovementWaypointIndex;
    private float pathDistance;
    private final Vector2 renderGridPosition = new Vector2();
    private final Vector2 renderTangent = new Vector2();

    public Vehicle(int startX, int startY) {
        this.currentX = startX;
        this.currentY = startY;
        this.targetX = startX;
        this.targetY = startY;
        this.previousX = startX;
        this.previousY = startY;
        this.progress = 0f;
        this.currentSpeed = 0f;
        this.targetSpeed = 0f;
        this.movementSpeedScale = 0f;
        this.currentHeading = Direction.SOUTH;
        this.state = VehicleState.IDLE;
        this.renderGridPosition.set(startX, startY);
        this.renderTangent.set(directionToVector(currentHeading));
    }

    public abstract boolean canCarry(CargoType type);
    public abstract boolean isFacilityRelated(Facility facility);
    public abstract void interactWithFacility(Facility facility, GameModel model);
    public abstract boolean isCityRelated(City city);
    public abstract void interactWithCity(City city, GameModel model);

    public void update(float delta, GameModel model) {
        if (model == null) return;

        Map map = model.getMap();
        if (state == VehicleState.FROZEN || state == VehicleState.MAINTENANCE) return;

        if (state == VehicleState.LOADING || state == VehicleState.WAITING) {
            waitTimer += delta;
            if (waitTimer >= MAX_WAIT_TIME) {
                waitTimer = 0f;
                state = VehicleState.MOVING;
                ensureMovementPath(map);
            }
            return;
        }

        if (movementPath == null || isPathComplete()) {
            if (currentX == targetX && currentY == targetY && checkStopAndLoad(model)) {
                stopMotion();
                return;
            }
            ensureMovementPath(map);
        }

        if (state == VehicleState.MOVING) {
            advanceAlongPath(delta, model);
        }
    }

    private boolean checkStopAndLoad(GameModel model) {
        Map map = model.getMap();
        if (map == null || !map.hasStopAt(currentX, currentY)) {
            return false;
        }

        DebugLog.debug("\n--- VEHICLE AT (" + currentX + ", " + currentY + ") ---");
        DebugLog.debug("1. STOP FOUND! Rolling down the window to check neighbors...");

        int[][] directions = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};

        for (int[] dir : directions) {
            int checkX = currentX + dir[0];
            int checkY = currentY + dir[1];

            if (!map.isInBounds(checkX, checkY)) continue;

            Tile neighborTile = map.getTile(checkX, checkY);
            DebugLog.debug("  -> Looking at neighbor (" + checkX + ", " + checkY + "): It is a " + neighborTile.getClass().getSimpleName());

            if (neighborTile instanceof FacilityTile) {
                Facility facility = ((FacilityTile) neighborTile).getFacility();
                DebugLog.debug("  -> FACILITY TILE SPOTTED! Belongs to: " + facility.getName());
                DebugLog.debug("  -> Asking vehicle if it cares about this facility...");

                if (isFacilityRelated(facility)) {
                    DebugLog.debug("  -> SUCCESS! Vehicle is stopping to load/unload!");
                    state = VehicleState.LOADING;
                    interactWithFacility(facility, model);
                    return true;
                }

                DebugLog.debug("  -> FAILED: Vehicle says this facility is irrelevant.");
            } else if (neighborTile instanceof CityTile) {
                City city = ((CityTile) neighborTile).getCity();

                if (isCityRelated(city)) {
                    DebugLog.debug("  -> SUCCESS! Vehicle is stopping to load/unload at City!");
                    state = VehicleState.LOADING;
                    interactWithCity(city, model);
                    return true;
                }
            }
        }

        DebugLog.debug("-> Leaving stop. No related city/facility found adjacent to this stop.");
        DebugLog.debug("-----------------------------------\n");
        return false;
    }

    private void ensureMovementPath(Map map) {
        if (map == null) {
            becomeIdle();
            return;
        }

        if (movementPath != null && !isPathComplete() && activePath != null && !activePath.isEmpty()) {
            state = VehicleState.MOVING;
            updateTargetFromActivePath();
            syncRenderFromPath();
            return;
        }

        if (route == null || route.getStopCount() == 0) {
            becomeIdle();
            return;
        }

        if (activePath == null) {
            activePath = new ArrayList<>();
        }

        if (activePath.isEmpty()) {
            Stop targetStop = route.getStop(currentStopIndex);

            if (currentX == targetStop.getGridX() && currentY == targetStop.getGridY()) {
                currentStopIndex++;
                targetStop = route.getStop(currentStopIndex);
                DebugLog.debug("[GPS] Already at stop. Re-routing to next stop: " + targetStop.getDisplayName());
            }

            activePath = RoadPathfinder.findPath(map, currentX, currentY, targetStop.getGridX(), targetStop.getGridY());

            if (activePath == null || activePath.isEmpty()) {
                DebugLog.debug("[GPS ERROR] Cannot find a connected road to " + targetStop.getDisplayName());
                becomeIdle();
                return;
            }
        }

        movementPath = VehicleMovementPath.fromTilePath(currentX, currentY, activePath);
        pathDistance = 0f;
        nextMovementWaypointIndex = movementPath.getWaypointCount() > 1 ? 1 : 0;
        updateTargetFromActivePath();
        syncRenderFromPath();
        state = VehicleState.MOVING;
    }

    private void advanceAlongPath(float delta, GameModel model) {
        if (delta <= 0f || movementPath == null || movementPath.getLength() <= EPSILON) {
            return;
        }

        updateSpeed(delta);
        float distanceToTravel = currentSpeed * delta;

        while (distanceToTravel > EPSILON && state == VehicleState.MOVING && movementPath != null) {
            if (nextMovementWaypointIndex >= movementPath.getWaypointCount()) {
                finishPathAtCurrentTile();
                return;
            }

            VehicleMovementPath.Waypoint nextWaypoint = movementPath.getWaypoint(nextMovementWaypointIndex);
            float distanceToWaypoint = nextWaypoint.getDistance() - pathDistance;

            if (distanceToWaypoint <= distanceToTravel + EPSILON) {
                pathDistance = nextWaypoint.getDistance();
                syncRenderFromPath();
                distanceToTravel = Math.max(0f, distanceToTravel - Math.max(0f, distanceToWaypoint));

                arriveAtWaypoint(nextWaypoint, model);
                if (state != VehicleState.MOVING) {
                    return;
                }

                if (activePath == null || activePath.isEmpty()) {
                    finishPathAtCurrentTile();
                    return;
                }

                updateTargetFromActivePath();
                updateProgressFromPath();
            } else {
                pathDistance += distanceToTravel;
                syncRenderFromPath();
                updateProgressFromPath();
                return;
            }
        }
    }

    private void arriveAtWaypoint(VehicleMovementPath.Waypoint waypoint, GameModel model) {
        previousX = currentX;
        previousY = currentY;
        currentX = waypoint.getX();
        currentY = waypoint.getY();

        if (activePath != null && !activePath.isEmpty()) {
            activePath.remove(0);
        }

        nextMovementWaypointIndex++;
        progress = 0f;
        updateTargetFromActivePath();

        if (checkStopAndLoad(model)) {
            stopMotion();
        }
    }

    private void finishPathAtCurrentTile() {
        movementPath = null;
        pathDistance = 0f;
        nextMovementWaypointIndex = 0;
        targetX = currentX;
        targetY = currentY;
        progress = 0f;
    }

    private boolean isPathComplete() {
        return movementPath != null && pathDistance >= movementPath.getLength() - EPSILON;
    }

    private void updateSpeed(float delta) {
        float speedScale = movementPath.getMinimumSpeedScale(pathDistance, TURN_SLOWDOWN_LOOKAHEAD_GRID);
        targetSpeed = speed * speedScale;
        float maxChange = (targetSpeed < currentSpeed ? BRAKING_GRID_PER_SECOND : ACCELERATION_GRID_PER_SECOND) * delta;
        currentSpeed = moveTowards(currentSpeed, targetSpeed, maxChange);
        movementSpeedScale = speed <= EPSILON ? 0f : currentSpeed / speed;
    }

    private float moveTowards(float current, float target, float maxChange) {
        if (Math.abs(target - current) <= maxChange) {
            return target;
        }
        return current + Math.signum(target - current) * maxChange;
    }

    private void updateTargetFromActivePath() {
        if (activePath != null && !activePath.isEmpty()) {
            Vector2 nextStep = activePath.get(0);
            targetX = Math.round(nextStep.x);
            targetY = Math.round(nextStep.y);
        } else {
            targetX = currentX;
            targetY = currentY;
        }
    }

    private void syncRenderFromPath() {
        if (movementPath == null) {
            renderGridPosition.set(currentX, currentY);
            if (renderTangent.isZero(EPSILON)) {
                renderTangent.set(directionToVector(currentHeading));
            }
            return;
        }

        VehicleMovementPath.Sample sample = movementPath.sample(pathDistance);
        renderGridPosition.set(sample.getPosition());
        Vector2 tangent = sample.getTangent();
        if (!tangent.isZero(EPSILON)) {
            renderTangent.set(tangent);
            currentHeading = headingFromTangent(tangent);
        }
    }

    private void updateProgressFromPath() {
        if (movementPath == null
            || nextMovementWaypointIndex <= 0
            || nextMovementWaypointIndex >= movementPath.getWaypointCount()) {
            progress = 0f;
            return;
        }

        float previousDistance = movementPath.getWaypoint(nextMovementWaypointIndex - 1).getDistance();
        float nextDistance = movementPath.getWaypoint(nextMovementWaypointIndex).getDistance();
        float span = nextDistance - previousDistance;
        progress = span <= EPSILON ? 0f : clamp01((pathDistance - previousDistance) / span);
    }

    private void stopMotion() {
        currentSpeed = 0f;
        targetSpeed = 0f;
        movementSpeedScale = 0f;
    }

    private void becomeIdle() {
        state = VehicleState.IDLE;
        activePath.clear();
        movementPath = null;
        pathDistance = 0f;
        nextMovementWaypointIndex = 0;
        targetX = currentX;
        targetY = currentY;
        progress = 0f;
        stopMotion();
        renderGridPosition.set(currentX, currentY);
    }

    public Direction getCurrentHeading() {
        return currentHeading;
    }

    public int getPreviousX() {
        return previousX;
    }

    public int getPreviousY() {
        return previousY;
    }

    public float getMovementSpeedScale() {
        return movementSpeedScale;
    }

    public Vector2 getRenderGridPosition() {
        return renderGridPosition.cpy();
    }

    public Vector2 getRenderTangent() {
        return renderTangent.cpy();
    }

    public float getCurrentSpeed() {
        return currentSpeed;
    }

    public String getVehicleLevel() {
        return vehicleLevel;
    }

    public void setVehicleLevel(String vehicleLevel) {
        this.vehicleLevel = LEVEL_2.equals(vehicleLevel) ? LEVEL_2 : LEVEL_1;
    }

    public void setRoute(Route route) {
        this.route = route;
        this.activePath.clear();
        this.movementPath = null;
        this.pathDistance = 0f;
        this.nextMovementWaypointIndex = 0;
        this.progress = 0f;
        this.targetX = currentX;
        this.targetY = currentY;
        this.renderGridPosition.set(currentX, currentY);

        if (route == null || route.getStopCount() == 0) {
            this.currentStopIndex = 0;
            becomeIdle();
            return;
        }

        int bestIndex = 0;
        int minDistance = Integer.MAX_VALUE;

        for (int i = 0; i < route.getStopCount(); i++) {
            Stop stop = route.getStop(i);
            int dist = Math.abs(currentX - stop.getGridX()) + Math.abs(currentY - stop.getGridY());

            if (dist < minDistance) {
                minDistance = dist;
                bestIndex = i;
            }
        }

        this.currentStopIndex = bestIndex;
        DebugLog.debug("[Dispatch]" + getClass().getName() + " received route. Nearest starting stop is Stop #" + (bestIndex + 1));
    }

    public Route getRoute() {
        return route;
    }

    public int getCurrentStopIndex() {
        return currentStopIndex;
    }

    private Direction headingFromTangent(Vector2 tangent) {
        if (Math.abs(tangent.x) >= Math.abs(tangent.y)) {
            return tangent.x >= 0f ? Direction.EAST : Direction.WEST;
        }
        return tangent.y >= 0f ? Direction.NORTH : Direction.SOUTH;
    }

    private Vector2 directionToVector(Direction direction) {
        switch (direction) {
            case NORTH: return new Vector2(0f, 1f);
            case SOUTH: return new Vector2(0f, -1f);
            case EAST: return new Vector2(1f, 0f);
            case WEST: return new Vector2(-1f, 0f);
            default: return new Vector2(0f, 1f);
        }
    }

    private float clamp01(float value) {
        return Math.max(0f, Math.min(1f, value));
    }
}
