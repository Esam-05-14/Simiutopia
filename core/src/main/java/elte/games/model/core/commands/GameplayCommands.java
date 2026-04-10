package elte.games.model.core.commands;

import java.util.List;

public interface GameplayCommands {
    ActionResult placeStop(int x, int y);
    ActionResult buildRoadPath(List<GridPoint> path);
    ActionResult buildBridgePath(List<GridPoint> path);
    ActionResult removeRoad(int x, int y);
    ActionResult spawnVehicle(int x, int y, String vehicleClass, String cargo, String level, String routeName);
    ActionResult finalizeCurrentRoute();
    void startNewRoute(String routeName);
    ActionResult addStopToRoute(int x, int y);
}
