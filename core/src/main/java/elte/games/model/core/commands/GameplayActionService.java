package elte.games.model.core.commands;

import com.badlogic.gdx.math.Vector2;
import elte.games.model.core.GameModel;
import elte.games.model.core.Transport.Route;
import elte.games.model.core.Transport.Stop;
import elte.games.model.core.Transport.Truck;
import elte.games.model.core.enums.CargoType;
import elte.games.model.core.enums.TransactionType;
import elte.games.model.core.enums.TruckType;
import elte.games.model.core.map.*;

import java.util.ArrayList;
import java.util.List;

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
    public ActionResult buildBridgePath(List<GridPoint> path) {
        ActionResult validation = validateBridgePath(path);
        if (!validation.success()) {
            return validation;
        }

        // Bridges are expensive! ($1,000 per tile)
        long costPerTile = 1000L;
        long totalCost = path.size() * costPerTile;

        if (model.getEconomy().getBalance() < totalCost) {
            return ActionResult.fail("Insufficient funds! Bridge costs $" + totalCost + ".");
        }

        model.getEconomy().deductExpense(totalCost, TransactionType.BRIDGE_COST);
        commitPath(path);

        return ActionResult.ok("Bridge built successfully for $" + totalCost + ".");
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
        Truck deliveryTruck = new Truck(x, y, TruckType.PAPER_TRUCK, CargoType.TIN_PAPER);
        deliveryTruck.cheatFillCargo();

        deliveryTruck.setRoute(pendingRoute);

        model.addVehicle(deliveryTruck);



        pendingRoute = null;
        return ActionResult.ok("Vroom! Vehicle spawned and routing successfully at " + x + ", " + y+" with cost " + vehicleCost + "." );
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
    private ActionResult validateBridgePath(List<GridPoint> path) {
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
        System.out.println("Started building new route: " + routeName);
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

}
