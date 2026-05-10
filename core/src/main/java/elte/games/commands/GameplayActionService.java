package elte.games.commands;

import com.badlogic.gdx.math.Vector2;
import elte.games.commands.ActionResult;
import elte.games.commands.GridPoint;
import elte.games.enums.*;
import elte.games.model.core.GameModel;
import elte.games.model.core.Transport.Bus;
import elte.games.model.core.Transport.Route;
import elte.games.model.core.Transport.Stop;
import elte.games.model.core.Transport.Truck;
import elte.games.model.core.Transport.RoadPathfinder;
import elte.games.model.core.Transport.Van;
import elte.games.model.core.Transport.Vehicle;
import elte.games.model.core.map.*;
import elte.games.model.core.map.BridgeTile;
import elte.games.model.core.map.*;
import elte.games.util.DebugLog;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class GameplayActionService implements GameplayCommands {
    private static final int MIN_BRIDGE_WATER_SPAN_TILES = 2;

    private final GameModel model;
    private Route pendingRoute;

    public GameplayActionService(GameModel model) {
        this.model = model;
    }

    @Override
    public ActionResult placeStop(int x, int y) {
        long stopCost = 500L;

        if (model.getEconomy().getBalance() < stopCost) {
            return ActionResult.fail("Cannot afford stop! Need $" + stopCost);
        }

        elte.games.model.core.map.Map.StopPlacementResult result = model.placeStopAt(x, y);
        if (result.isSuccess()) {
            model.getEconomy().deductExpense(stopCost, TransactionType.BUILD_COST);
            return ActionResult.ok(result.getMessage());
        }

        return ActionResult.fail(result.getMessage());
    }

    @Override
    public ActionResult buildRoadPath(List<GridPoint> path) {
        ActionResult validation = validateRoadPath(path);
        if (!validation.success()) {
            return validation;
        }

        // 1. Calculate the cost ($100 per tile)
        long costPerTile = 100L;
        long totalCost = path.size() * costPerTile;

        // 2. Check the bank balance!
        if (model.getEconomy().getBalance() < totalCost) {
            return ActionResult.fail("Not enough money! You need $" + totalCost + " to build this road.");
        }

        // 3. Deduct the money and commit the build
        model.getEconomy().deductExpense(totalCost, TransactionType.ROAD_COST);
        commitPath(path);

        return ActionResult.ok("Road built successfully for $" + totalCost + ".");
    }

    @Override
    public ActionResult buildBridgePath(List<GridPoint> path, BridgeType type) {
        if (type == null) {
            return ActionResult.fail("Bridge placement failed: no bridge type selected.");
        }

        ActionResult validation = validateBridgePath(path, type);
        if (!validation.success()) {
            return validation;
        }

        long costPerTile = type.getCostPerTile();
        long totalCost = path.size() * costPerTile;

        if (model.getEconomy().getBalance() < totalCost) {
            return ActionResult.fail("Insufficient funds! " + type.name() + " bridge costs $" + totalCost + ".");
        }



        // Determine orientation from the path
        boolean isHorizontal = path.size() >= 2
            && path.get(0).y() == path.get(path.size() - 1).y();
        model.getEconomy().deductExpense(totalCost, TransactionType.BRIDGE_COST);
//        commitPath(path);

        // Place tiles: roads on land, typed bridge tiles on water
        elte.games.model.core.map.Map map = model.getMap();
        for (GridPoint p : path) {
            Tile tile = map.getTile(p.x(), p.y());
            if (tile instanceof WaterTile) {
                map.setTile(p.x(), p.y(), new BridgeTile(p.x(), p.y(), type, isHorizontal));
            } else {
                map.addRoadByCoordinates(p.x(), p.y());
            }
        }
        map.updateAllRoadConnections();

        return ActionResult.ok(type.name() + " bridge built for $" + totalCost + ".");
    }

    @Override
    public ActionResult removeRoad(int x, int y) {
        model.removeRoadAt(x, y);
        return ActionResult.ok("Road removed.");
    }

    @Override
    public ActionResult spawnVehicle(int x, int y) {
        if (!(model.getMap().getTile(x, y) instanceof RoadTile)) {
            return ActionResult.fail("Error: Vehicles can only be spawned on roads or bridges!");
        }

        if (model.hasVehicleAt(x, y)) {
            return ActionResult.fail("Traffic Jam! You cannot spawn a car on top of another car.");
        }

        // Safety check: Did they actually make a route?
        if (pendingRoute == null || pendingRoute.getStopCount() < 2) {
            return ActionResult.fail("Error: A truck needs a route with at least 2 stops!");
        }
        long vehicleCost = 15000L;
        // 2. Check balance
        if (model.getEconomy().getBalance() < vehicleCost) {
            return ActionResult.fail("Cannot afford vehicle! Need $" + vehicleCost);
        }
        // 3. Deduct the money (Assuming you have a VEHICLE_PURCHASE enum, or just use BUILD_COST)
        model.getEconomy().deductExpense(vehicleCost, TransactionType.VEHICLE_PURCHASE);

        // 4. Actually spawn the truck
        Bus bus = new Bus(x, y);
//        deliveryTruck.cheatFillCargo();

        bus.setRoute(pendingRoute);

        model.addVehicle(bus);



        pendingRoute = null;
        return ActionResult.ok("Vroom! Vehicle spawned and routing successfully at " + x + ", " + y+" with cost " + vehicleCost + "." );
    }

    @Override
    public ActionResult spawnVehicle(int x, int y, String vehicleClass, String cargo, String level, String routeName) {
        if (!(model.getMap().getTile(x, y) instanceof RoadTile)) {
            return ActionResult.fail("Vehicles can only be spawned on roads!");
        }
        if (model.hasVehicleAt(x, y)) {
            return ActionResult.fail("A vehicle is already here!");
        }

        // Find the saved route by name
        Route template = null;
        for (Route r : model.getAllRoutes()) {
            if (r.getName().equals(routeName)) {
                template = r;
                break;
            }
        }
        if (template == null || template.getStopCount() < 2) {
            return ActionResult.fail("Route '" + routeName + "' not found or has fewer than 2 stops.");
        }

        long vehicleCost = 15000L;
        if (model.getEconomy().getBalance() < vehicleCost) {
            return ActionResult.fail("Cannot afford vehicle! Need $" + vehicleCost);
        }
        model.getEconomy().deductExpense(vehicleCost, TransactionType.VEHICLE_PURCHASE);

        // Copy the route so each vehicle gets its own instance
        Route vehicleRoute = new Route(template.getName());
        for (int i = 0; i < template.getStopCount(); i++) {
            vehicleRoute.addStop(template.getStop(i));
        }

        // Create the vehicle based on class
        CargoType selectedCargo = CargoType.PASSENGERS;
        if (!"Bus".equals(vehicleClass)) {
            selectedCargo = CargoType.valueOf(cargo);
        }

        Vehicle newVehicle;
        if ("Van".equals(vehicleClass)) {
            VanType vType = mapCargoToVanType(selectedCargo);
            newVehicle = new Van(x, y, vType, selectedCargo);
        } else if ("Bus".equals(vehicleClass)) {
            newVehicle = new Bus(x, y);
        } else {
            TruckType tType = mapCargoToTruckType(selectedCargo);
            Truck truck = new Truck(x, y, tType, selectedCargo);
            truck.cheatFillCargo();
            newVehicle = truck;
        }

        newVehicle.setVehicleLevel(level);
        newVehicle.setRoute(vehicleRoute);
        model.addVehicle(newVehicle);

        return ActionResult.ok(level + " " + vehicleClass + " spawned on route '" + routeName + "' for $" + vehicleCost + ".");
    }

    @Override
    public ActionResult spawnVehicleOnRoute(String vehicleClass, String cargo, String level, String routeName) {
        // Find the route
        Route template = null;
        for (Route r : model.getAllRoutes()) {
            if (r.getName().equals(routeName)) {
                template = r;
                break;
            }
        }
        if (template == null || template.getStopCount() < 2) {
            return ActionResult.fail("Route '" + routeName + "' not found or has fewer than 2 stops.");
        }

        // Auto-pick spawn location: first stop in the route
        Stop firstStop = template.getStop(0);
        int spawnX = firstStop.getGridX();
        int spawnY = firstStop.getGridY();

        if (!(model.getMap().getTile(spawnX, spawnY) instanceof RoadTile)) {
            return ActionResult.fail("First stop tile is not a valid road. Cannot spawn here.");
        }
        if (model.hasVehicleAt(spawnX, spawnY)) {
            return ActionResult.fail("Another vehicle is already at the first stop. Try again later.");
        }

        // Check route connectivity: verify a path exists between each consecutive pair of stops
        elte.games.model.core.map.Map map = model.getMap();
        for (int i = 0; i < template.getStopCount() - 1; i++) {
            Stop from = template.getStop(i);
            Stop to = template.getStop(i + 1);
            java.util.List<Vector2> path = RoadPathfinder.findPath(
                map, from.getGridX(), from.getGridY(), to.getGridX(), to.getGridY());
            if (path == null || path.isEmpty()) {
                return ActionResult.fail("No road connection between "
                    + from.getDisplayName() + " and " + to.getDisplayName() + ". Fix roads first.");
            }
        }
        // Also check last→first for circular routes
        Stop last = template.getStop(template.getStopCount() - 1);
        Stop first = template.getStop(0);
        java.util.List<Vector2> loopPath = RoadPathfinder.findPath(
            map, last.getGridX(), last.getGridY(), first.getGridX(), first.getGridY());
        if (loopPath == null || loopPath.isEmpty()) {
            return ActionResult.fail("No road connection between "
                + last.getDisplayName() + " and " + first.getDisplayName() + ". Fix roads first.");
        }

        // All checks pass — delegate to the coordinate-based overload
        return spawnVehicle(spawnX, spawnY, vehicleClass, cargo, level, routeName);
    }

    private TruckType mapCargoToTruckType(CargoType cargo) {
        if (cargo == CargoType.WOOD || cargo == CargoType.FURNITURE) return TruckType.WOOD_TRUCK;
        if (cargo == CargoType.IRON || cargo == CargoType.STEEL) return TruckType.STEEL_TRUCK;
        return TruckType.PAPER_TRUCK;
    }

    private VanType mapCargoToVanType(CargoType cargo) {
        if (cargo == CargoType.WOOD || cargo == CargoType.FURNITURE) return VanType.WOOD_VAN;
        if (cargo == CargoType.IRON || cargo == CargoType.STEEL) return VanType.STEEL_VAN;
        return VanType.PAPER_VAN;
    }

    @Override
    public ActionResult clearForest(int x, int y) {
        Tile tile = model.getMap().getTile(x, y);

        // 1. Make sure it is actually a forest
        if (!(tile instanceof ForestTile)) {
            return ActionResult.fail("There is no forest here to clear. Trying for road...");
        }

        ForestTile forest = (ForestTile) tile;

        // 2. Make sure it isn't already cleared
        if (forest.isCleared()) {
            return ActionResult.fail("This forest is already cleared.");
        }

        // 3. Get the cost ($50)
        long clearCost = forest.getBuildCost();

        // 4. Check the bank balance!
        if (model.getEconomy().getBalance() < clearCost) {
            return ActionResult.fail("Insufficient funds! You need $" + clearCost + " to clear this land.");
        }

        // 5. Deduct the money and physically alter the map
        model.getEconomy().deductExpense(clearCost, TransactionType.DEMOLITION);
        model.removeForestAt(x, y);

        return ActionResult.ok("Timber! Forest cleared for $" + clearCost + ".");
    }

    private ActionResult validateBridgePath(List<GridPoint> path, BridgeType type) {
        if (path == null || path.size() < 3) {
            return ActionResult.fail("Bridge placement failed: bridge must connect land to land across water.");
        }

        if (!isContinuousPath(path)) {
            return ActionResult.fail("Bridge placement failed: selected path is not continuous.");
        }

        GridPoint start = path.get(0);
        GridPoint end = path.get(path.size() - 1);
        Tile startTile = model.getMap().getTile(start.x(), start.y());
        Tile endTile = model.getMap().getTile(end.x(), end.y());

        if (!isValidBridgeEndpoint(startTile) || !isValidBridgeEndpoint(endTile)) {
            return ActionResult.fail("Bridge placement failed: bridge must start and end on valid land.");
        }

        int firstWaterIndex = -1;
        int lastWaterIndex = -1;
        for (int i = 1; i < path.size() - 1; i++) {
            GridPoint p = path.get(i);
            Tile tile = model.getMap().getTile(p.x(), p.y());
            if (tile == null) {
                return ActionResult.fail("Bridge placement failed: path goes out of map bounds.");
            }
            if (tile instanceof CityTile || tile instanceof FacilityTile) {
                return ActionResult.fail("Bridge placement failed: path cannot cross city/facility tiles.");
            }
            if (tile instanceof WaterTile) {
                if (firstWaterIndex == -1) {
                    firstWaterIndex = i;
                }
                lastWaterIndex = i;
            }
        }

        if (firstWaterIndex == -1) {
            return ActionResult.fail("Bridge placement failed: bridge must span water between the two land sides.");
        }

        for (int i = firstWaterIndex; i <= lastWaterIndex; i++) {
            GridPoint p = path.get(i);
            Tile tile = model.getMap().getTile(p.x(), p.y());
            if (!(tile instanceof WaterTile)) {
                return ActionResult.fail("Bridge placement failed: water crossing must be continuous.");
            }
        }

        int waterSpan = lastWaterIndex - firstWaterIndex + 1;
        if (waterSpan < MIN_BRIDGE_WATER_SPAN_TILES) {
            return ActionResult.fail("Bridge placement failed: water span is too short for a valid crossing.");
        }

        if (waterSpan > type.getMaxDistance()) {
            return ActionResult.fail("Bridge placement failed: water span is " + waterSpan
                + " tiles. " + type.name() + " bridges support max " + type.getMaxDistance() + ".");
        }

        return ActionResult.ok("Bridge path valid.");
    }

    private ActionResult validateRoadPath(List<GridPoint> path) {
        if (path == null || path.isEmpty()) {
            return ActionResult.fail("Road placement failed: path is empty.");
        }

        for (GridPoint p : path) {
            Tile tile = model.getMap().getTile(p.x(), p.y());
            if (tile == null) {
                return ActionResult.fail("Road placement failed: path goes out of map bounds.");
            }
            if (tile instanceof WaterTile) {
                return ActionResult.fail("Road placement failed: normal roads cannot be built on water.");
            }
        }

        return ActionResult.ok("Road path valid.");
    }

    private void commitPath(List<GridPoint> path) {
        List<Vector2> vectorPath = new ArrayList<>();
        if (path != null) {
            for (GridPoint p : path) {
                vectorPath.add(new Vector2(p.x(), p.y()));
            }
        }
        model.buildRoadPath(vectorPath);
    }

    private boolean isValidBridgeEndpoint(Tile tile) {
        if (tile == null) return false;
        if (tile instanceof WaterTile) return false;
        return !(tile instanceof CityTile) && !(tile instanceof FacilityTile);
    }

    private boolean isContinuousPath(List<GridPoint> path) {
        for (int i = 1; i < path.size(); i++) {
            GridPoint prev = path.get(i - 1);
            GridPoint curr = path.get(i);
            int manhattan = Math.abs(prev.x() - curr.x()) + Math.abs(prev.y() - curr.y());
            if (manhattan != 1) {
                return false;
            }
        }
        return true;
    }
    //assign route logic
    public void startNewRoute(String routeName) {
        this.pendingRoute = new Route(routeName);
        DebugLog.debug("Started building new route: " + routeName);
    }

    public ActionResult addStopToRoute(int x, int y) {
        if (pendingRoute == null) {
            return ActionResult.fail("You must click 'Assign Route' first!");
        }

        // Find the stop on the map at the clicked coordinates
        Stop clickedStop = null;
        for (Stop stop : model.getMap().getStops()) {
            if (stop.getGridX() == x && stop.getGridY() == y) {
                clickedStop = stop;
                break;
            }
        }

        if (clickedStop != null) {
            pendingRoute.addStop(clickedStop);
            return ActionResult.ok("Added " + clickedStop.getDisplayName() + " to the route.");
        }

        return ActionResult.fail("There is no Stop at this location.");
    }

    @Override
    public List<Stop> getAvailableStops() {
        return model.getMap().getStops();
    }

    @Override
    public ActionResult createRouteFromStops(String routeName, List<Stop> stops) {
        if (routeName == null || routeName.trim().isEmpty()) {
            return ActionResult.fail("Route name cannot be empty.");
        }
        if (model.isRouteNameTaken(routeName)) {
            return ActionResult.fail("Route name '" + routeName + "' is already taken.");
        }
        if (stops == null || stops.size() < 2) {
            return ActionResult.fail("Route must contain at least 2 stops.");
        }
        if (hasDuplicateStops(stops)) {
            return ActionResult.fail("Route cannot contain duplicate stops.");
        }

        // Build pendingRoute (live working copy for Buy Vehicle)
        this.pendingRoute = new Route(routeName);
        for (Stop s : stops) {
            pendingRoute.addStop(s);
        }

        // Save a separate copy to persistent storage
        Route saved = new Route(routeName);
        for (Stop s : stops) {
            saved.addStop(s);
        }
        model.addRoute(saved);

        DebugLog.debug("Route '" + routeName + "' created with " + stops.size() + " stops.");
        return ActionResult.ok("Route '" + routeName + "' created with " + stops.size() + " stops.");
    }

    private boolean hasDuplicateStops(List<Stop> stops) {
        Set<Long> seenStopTiles = new HashSet<>();
        for (Stop stop : stops) {
            if (stop == null) {
                return true;
            }
            long key = (((long) stop.getGridX()) << 32) ^ (stop.getGridY() & 0xffffffffL);
            if (!seenStopTiles.add(key)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String getPendingRouteSummary() {
        if (pendingRoute == null || pendingRoute.getStopCount() == 0) {
            return null;
        }
        int count = pendingRoute.getStopCount();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            Stop s = pendingRoute.getStop(i);
            String name = s.getDisplayName();
            if (name.length() > 12) {
                name = name.substring(0, 9) + "...";
            }
            if (i > 0) sb.append(" > ");
            sb.append(name);
        }
        sb.append(" (").append(count).append(" stops)");
        return sb.toString();
    }

}
