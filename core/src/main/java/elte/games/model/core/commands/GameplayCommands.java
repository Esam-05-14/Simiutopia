package elte.games.model.core.commands;

import java.util.List;

public interface GameplayCommands {
    ActionResult placeStop(int x, int y);
    ActionResult buildRoadPath(List<GridPoint> path);
    ActionResult buildBridgePath(List<GridPoint> path);
    ActionResult removeRoad(int x, int y);
    ActionResult spawnVehicle(int x, int y);
    void startNewRoute(String routeName);
    ActionResult addStopToRoute(int x, int y);
    ActionResult clearForest(int x, int y);
}
