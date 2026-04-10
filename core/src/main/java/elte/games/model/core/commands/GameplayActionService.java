package elte.games.model.core.commands;

import com.badlogic.gdx.math.Vector2;
import elte.games.model.core.GameModel;
import elte.games.model.core.Transport.Route;
import elte.games.model.core.Transport.Stop;
import elte.games.model.core.Transport.Truck;
import elte.games.model.core.Transport.Van;
import elte.games.model.core.Transport.Bus;
import elte.games.model.core.Transport.Vehicle;
import elte.games.model.core.enums.CargoType;
import elte.games.model.core.enums.TransactionType;
import elte.games.model.core.enums.TruckType;
import elte.games.model.core.enums.VanType;
import elte.games.model.core.map.CityTile;
import elte.games.model.core.map.FacilityTile;
import elte.games.model.core.map.RoadTile;
import elte.games.model.core.map.Tile;
import elte.games.model.core.map.WaterTile;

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
        model.getEconomy().deductExpense(totalCost, TransactionType.BUILD_COST);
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

        model.getEconomy().deductExpense(totalCost, TransactionType.BUILD_COST);
        commitPath(path);

        return ActionResult.ok("Bridge built successfully for $" + totalCost + ".");
    }

    @Override
    public ActionResult removeRoad(int x, int y) {
        model.removeRoadAt(x, y);
        return ActionResult.ok("Road removed.");
    }


    @Override
    public ActionResult spawnVehicle(int x, int y, String vClass, String cargoStr, String level, String routeName) {
        if (!(model.getMap().getTile(x, y) instanceof RoadTile)) {
            return ActionResult.fail("Error: Vehicles can only be spawned on roads or bridges!");
        }

        if (model.hasVehicleAt(x, y)) {
            return ActionResult.fail("Traffic Jam! You cannot spawn a car on top of another car.");
        }

        // --- NEW: Find the route by name! ---
        Route selectedRoute = null;
        for (Route r : model.getAllRoutes()) {
            if (r.getName().equals(routeName)) {
                selectedRoute = r;
                break;
            }
        }

        if (selectedRoute == null) {
            return ActionResult.fail("Error: Could not find the selected route!");
        }

        long vehicleCost = 15000L;
        if (model.getEconomy().getBalance() < vehicleCost) {
            return ActionResult.fail("Cannot afford vehicle! Need $" + vehicleCost);
        }

        model.getEconomy().deductExpense(vehicleCost, TransactionType.VEHICLE_PURCHASE);

        // 1. Figure out the CargoType safely
        CargoType selectedCargo = CargoType.PASSENGERS;
        if (!vClass.equals("Bus")) {
            selectedCargo = CargoType.valueOf(cargoStr);
        }

        // 2. Smart Logic: Determine TruckType and VanType based on the chosen Cargo
        TruckType tType = TruckType.PAPER_TRUCK; // Fallbacks
        VanType vType = VanType.PAPER_VAN;

        if (selectedCargo == CargoType.WOOD || selectedCargo == CargoType.FURNITURE) {
            tType = TruckType.WOOD_TRUCK;
            vType = VanType.WOOD_VAN;
        } else if (selectedCargo == CargoType.IRON || selectedCargo == CargoType.STEEL) {
            tType = TruckType.STEEL_TRUCK;
            vType = VanType.STEEL_VAN;
        } else if (selectedCargo == CargoType.TIN_PAPER || selectedCargo == CargoType.PROCESSED_PAPER) {
            tType = TruckType.PAPER_TRUCK;
            vType = VanType.PAPER_VAN;
        }

        // 3. Build the correct Vehicle
        Vehicle newVehicle = null;

        if (vClass.equals("Truck")) {
            Truck truck = new Truck(x, y, tType, selectedCargo);
            truck.cheatFillCargo();
            newVehicle = truck;
        }
        else if (vClass.equals("Van")) {
            newVehicle = new Van(x, y, vType, selectedCargo);
        }
        else if (vClass.equals("Bus")) {
            newVehicle = new Bus(x, y);
        }

        // 4. Assign the SPECIFIC route and dispatch
        if (newVehicle != null) {
            newVehicle.setRoute(selectedRoute); // <--- Uses the named route, not pendingRoute!
            model.addVehicle(newVehicle);

            return ActionResult.ok("Vroom! " + level + " " + vClass + " spawned on route: " + routeName);
        }

        return ActionResult.fail("Failed to build vehicle.");
    }

    // --- ADD THIS METHOD RIGHT BELOW spawnVehicle ---
    @Override
    public ActionResult finalizeCurrentRoute() {
        if (pendingRoute == null) {
            return ActionResult.fail("No route in progress.");
        }

        if (pendingRoute.getStopCount() < 2) {
            pendingRoute = null; // Discard it! Free up the name.
            return ActionResult.fail("Route canceled: You must select at least 2 stops.");
        }

        model.addRoute(pendingRoute);
        String savedName = pendingRoute.getName();
        pendingRoute = null; // Clear the clipboard
        return ActionResult.ok("Route '" + savedName + "' saved successfully!");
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
