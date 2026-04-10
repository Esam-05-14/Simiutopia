package elte.games.model.core.commands;

import elte.games.model.core.Transport.Stop;
import elte.games.model.core.enums.BridgeType;

import java.util.List;

public interface GameplayCommands {
    ActionResult placeStop(int x, int y);
    ActionResult buildRoadPath(List<GridPoint> path);
    ActionResult buildBridgePath(List<GridPoint> path, BridgeType type);
    ActionResult removeRoad(int x, int y);
    ActionResult spawnVehicle(int x, int y);
    void startNewRoute(String routeName);
    ActionResult addStopToRoute(int x, int y);
    List<Stop> getAvailableStops();
    ActionResult createRouteFromStops(String routeName, List<Stop> stops);
    String getPendingRouteSummary();
}
