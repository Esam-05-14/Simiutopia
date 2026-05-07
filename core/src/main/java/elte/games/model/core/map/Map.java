package elte.games.model.core.map;

import elte.games.model.core.Transport.Stop;
import elte.games.model.core.Transport.Road;

import elte.games.enums.BridgeType;
import elte.games.enums.TileType;
import elte.games.enums.Direction;

import com.badlogic.gdx.math.Vector2;


import java.util.ArrayList;
import java.util.List;

public class Map {
    private static final float DEFAULT_ROAD_SPEED_LIMIT = 1.0f;
    private static final int STOP_ZONE_PROXIMITY = 1;

    private Tile[][] tiles;
    private int width;
    private int height;
    private List<City> cities = new ArrayList<>();
    private List<Facility> facilities = new ArrayList<>();
    private List<Stop> stops = new ArrayList<>();
    private List<Road> roads = new ArrayList<>();
    private int nextStopId = 1;



    private List<Vector2> previewPath = new ArrayList<>();

    public List<Vector2> getPreviewPath() { return previewPath; }
    public void setPreviewPath(List<Vector2> path) { this.previewPath = path; }

    public Facility getFacilityAt(int currentX, int currentY) {

        for (Facility f : facilities){
            if (f.hasTileAt(currentX, currentY)){
                return  f;
            }
        }
        return  null;
    }

    public City getCityAt(int currentX, int currentY) {

        for (City c : cities){
            if (c.hasTileAt(currentX, currentY)){
                return  c;
            }
        }
        return  null;
    }

    public static class StopPlacementResult {
        private final boolean success;
        private final String message;
        private final Stop stop;

        public StopPlacementResult(boolean success, String message, Stop stop) {
            this.success = success;
            this.message = message;
            this.stop = stop;
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public Stop getStop() { return stop; }
    }

    public Tile getTile(int x, int y) {
        if (!isInBounds(x, y)) {
            return null;
        }
        return tiles[y][x];
    }
    public void setTile(int x, int y, Tile tile) {
        if (isInBounds(x, y)) {

            tiles[y][x] = tile;
        }
    }

    public void clearAllStops() {
        this.stops.clear(); // Use whatever your private List<Stop> is named
    }

    public boolean isInBounds(int x, int y) {
        return tiles != null
            && y >= 0 && y < tiles.length
            && x >= 0 && x < tiles[y].length;
    }

    public List<Tile> getNeighbours(Tile t) {
        List<Tile> neighbours = new ArrayList<>();

        if (t == null) {
            return neighbours;
        }

        int x = t.getGridX();
        int y = t.getGridY();

        if (isInBounds(x, y - 1)) {
            neighbours.add(getTile(x, y - 1)); // up (North)
        }
        if (isInBounds(x + 1, y)) {
            neighbours.add(getTile(x + 1, y)); // right (East)
        }
        if (isInBounds(x, y + 1)) {
            neighbours.add(getTile(x, y + 1)); // down (South)
        }
        if (isInBounds(x - 1, y)) {
            neighbours.add(getTile(x - 1, y)); // left (West)
        }

        return neighbours;
    }

    // Existing method using Tile object
    public void addRoad(Tile t) {
        if (t == null) return;
        addRoadByCoordinates(t.getGridX(), t.getGridY());
    }

    public void addRoadByCoordinates(int x, int y) {
        if (!isInBounds(x, y)) return;
        Tile currentTile = getTile(x, y);

        if (currentTile instanceof CityTile || currentTile instanceof FacilityTile) return;

        if (currentTile instanceof RoadTile) return;

        RoadTile newRoad;
        if (currentTile instanceof WaterTile) {
            newRoad = new BridgeTile(x, y); // Span the water!
        } else {
            newRoad = new RoadTile(x, y);   // Pave the grass!
        }

        tiles[y][x] = newRoad;

        if (isInBounds(x, y - 1) && getTile(x, y - 1) instanceof RoadTile) {
            newRoad.getConnections().add(Direction.SOUTH);
            ((RoadTile) getTile(x, y - 1)).getConnections().add(Direction.NORTH);
        }
        if (isInBounds(x, y + 1) && getTile(x, y + 1) instanceof RoadTile) {
            newRoad.getConnections().add(Direction.NORTH);
            ((RoadTile) getTile(x, y + 1)).getConnections().add(Direction.SOUTH);
        }
        if (isInBounds(x + 1, y) && getTile(x + 1, y) instanceof RoadTile) {
            newRoad.getConnections().add(Direction.WEST);
            ((RoadTile) getTile(x + 1, y)).getConnections().add(Direction.EAST);
        }
        if (isInBounds(x - 1, y) && getTile(x - 1, y) instanceof RoadTile) {
            newRoad.getConnections().add(Direction.EAST);
            ((RoadTile) getTile(x - 1, y)).getConnections().add(Direction.WEST);
        }
    }

    public void removeRoadByCoordinates(int x, int y) {
        if (!isInBounds(x, y)) return;
        Tile currentTile = getTile(x, y);

        if (currentTile instanceof RoadTile) {

            if (isInBounds(x, y - 1) && getTile(x, y - 1) instanceof RoadTile) {
                ((RoadTile) getTile(x, y - 1)).getConnections().remove(Direction.NORTH);
            }
            if (isInBounds(x, y + 1) && getTile(x, y + 1) instanceof RoadTile) {
                ((RoadTile) getTile(x, y + 1)).getConnections().remove(Direction.SOUTH);
            }
            if (isInBounds(x + 1, y) && getTile(x + 1, y) instanceof RoadTile) {
                ((RoadTile) getTile(x + 1, y)).getConnections().remove(Direction.EAST);
            }
            if (isInBounds(x - 1, y) && getTile(x - 1, y) instanceof RoadTile) {
                ((RoadTile) getTile(x - 1, y)).getConnections().remove(Direction.WEST);
            }

            if (currentTile instanceof BridgeTile) {
                tiles[y][x] = new WaterTile(x, y, false);
            } else {
                tiles[y][x] = new GrassTile(x, y); // Restores the grass
            }
            removeStopAt(x, y);
        }
    }

    private void removeStopAt(int x, int y) {
        if (stops == null || stops.isEmpty()) {
            return;
        }
        stops.removeIf(stop -> stop.getGridX() == x && stop.getGridY() == y);
    }

    private void updateRoadConnections(int x, int y) {
        RoadTile center = (RoadTile) getTile(x, y);
        center.getConnections().clear();

        // Check North (y - 1)
        if (isInBounds(x, y - 1) && getTile(x, y - 1) instanceof RoadTile) {
            center.getConnections().add(Direction.NORTH);
            ((RoadTile) getTile(x, y - 1)).getConnections().add(Direction.SOUTH);
        }
        // Check South (y + 1)
        if (isInBounds(x, y + 1) && getTile(x, y + 1) instanceof RoadTile) {
            center.getConnections().add(Direction.SOUTH);
            ((RoadTile) getTile(x, y + 1)).getConnections().add(Direction.NORTH);
        }
        // Check East (x + 1)
        if (isInBounds(x + 1, y) && getTile(x + 1, y) instanceof RoadTile) {
            center.getConnections().add(Direction.EAST);
            ((RoadTile) getTile(x + 1, y)).getConnections().add(Direction.WEST);
        }
        // Check West (x - 1)
        if (isInBounds(x - 1, y) && getTile(x - 1, y) instanceof RoadTile) {
            center.getConnections().add(Direction.WEST);
            ((RoadTile) getTile(x - 1, y)).getConnections().add(Direction.EAST);
        }
    }
    public void updateAllRoadConnections() {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Tile t = tiles[y][x];
                if (t instanceof RoadTile) {
                    RoadTile road = (RoadTile) t;
                    road.getConnections().clear(); // Reset

                    // Check all 4 directions and add them to the Set!
                    if (isRoad(x, y + 1)) road.getConnections().add(Direction.NORTH);
                    if (isRoad(x, y - 1)) road.getConnections().add(Direction.SOUTH);
                    if (isRoad(x + 1, y)) road.getConnections().add(Direction.EAST);
                    if (isRoad(x - 1, y)) road.getConnections().add(Direction.WEST);
                }
            }
        }
    }

    private boolean isRoad(int x, int y) {
        if (!isInBounds(x, y)) return false;
        return tiles[y][x] instanceof RoadTile;
    }
    public boolean canBuildBridge(int startX, int startY, int endX, int endY, BridgeType type) {
        System.out.println("--- Attempting to build bridge ---");
        System.out.println("Start: (" + startX + ", " + startY + ") -> End: (" + endX + ", " + endY + ")");

        // 1. Must be a perfectly straight line
        if (startX != endX && startY != endY) {
            System.out.println("FAIL: Bridge is not a straight line on the grid.");
            return false;
        }

        // 2. Enforce Max Distance limits
        int distance = Math.abs(startX - endX) + Math.abs(startY - endY) - 1;
        if (distance < 1 || distance > type.getMaxDistance()) {
            System.out.println("FAIL: Distance is " + distance + ". Max allowed for " + type.name() + " is " + type.getMaxDistance());
            return false;
        }

        // 3. Ensure Start and End are Land
        Tile startTile = getTile(startX, startY);
        Tile endTile = getTile(endX, endY);
        if (startTile == null || startTile.getType() == TileType.WATER) {
            System.out.println("FAIL: Start tile is water (or off map). Must start on land!");
            return false;
        }
        if (endTile == null || endTile.getType() == TileType.WATER) {
            System.out.println("FAIL: End tile is water (or off map). Must end on land!");
            return false;
        }

        // 4. Ensure EVERY tile in between is WATER
        int dx = Integer.compare(endX, startX);
        int dy = Integer.compare(endY, startY);
        int currentX = startX + dx;
        int currentY = startY + dy;

        while (currentX != endX || currentY != endY) {
            Tile midTile = getTile(currentX, currentY);
            if (midTile == null || midTile.getType() != TileType.WATER) {
                System.out.println("FAIL: Found a non-water tile at (" + currentX + ", " + currentY + ") in the middle of the bridge.");
                return false;
            }
            currentX += dx;
            currentY += dy;
        }

        System.out.println("SUCCESS: Bridge is valid!");
        return true;
    }
//    public boolean canBuildBridge(int startX, int startY, int endX, int endY, BridgeType type) {
//        // 1. Must be a perfectly straight horizontal or vertical line
//        if (startX != endX && startY != endY) return false;
//
//        // 2. Enforce Max Distance limits
//        int distance = Math.abs(startX - endX) + Math.abs(startY - endY) - 1;
//        if (distance < 1 || distance > type.getMaxDistance()) return false;
//
//        // 3. Ensure Start and End are Land (Not Water)
//        Tile startTile = getTile(startX, startY);
//        Tile endTile = getTile(endX, endY);
//        if (startTile == null || startTile.getType() == TileType.WATER ||
//            endTile == null || endTile.getType() == TileType.WATER) {
//            return false;
//        }
//
//        // 4. Ensure EVERY tile in between is WATER
//        int dx = Integer.compare(endX, startX);
//        int dy = Integer.compare(endY, startY);
//        int currentX = startX + dx;
//        int currentY = startY + dy;
//
//        while (currentX != endX || currentY != endY) {
//            Tile midTile = getTile(currentX, currentY);
//            if (midTile == null || midTile.getType() != TileType.WATER) {
//                return false; // We hit an island or edge!
//            }
//            currentX += dx;
//            currentY += dy;
//        }
//
//        return true;
//    }

    public void buildBridge(int startX, int startY, int endX, int endY, BridgeType type) {
        if (!canBuildBridge(startX, startY, endX, endY, type)) {
            System.out.println("Cannot build bridge here!");
            return;
        }

        int distance = Math.abs(startX - endX) + Math.abs(startY - endY) - 1;
        int totalCost = distance * type.getCostPerTile();

        // TODO: economy.deductExpense(totalCost);

        boolean isHorizontal = (startY == endY);
        int dx = Integer.compare(endX, startX);
        int dy = Integer.compare(endY, startY);
        int currentX = startX + dx;
        int currentY = startY + dy;

        // Replace the water tiles with bridge tiles
        while (currentX != endX || currentY != endY) {
            setTile(currentX, currentY, new BridgeTile(currentX, currentY, type, isHorizontal));
            currentX += dx;
            currentY += dy;
        }

        System.out.println("Built " + type.name() + " bridge! Cost: $" + totalCost);
    }

    public StopPlacementResult tryPlaceStop(int x, int y) {
        if (!isInBounds(x, y)) {
            return new StopPlacementResult(false, "Stop placement failed: outside map bounds.", null);
        }

        Tile tile = getTile(x, y);
        if (!(tile instanceof RoadTile)) {
            return new StopPlacementResult(false, "Stop placement failed: stops can only be placed on roads.", null);
        }

        if (hasStopAt(x, y)) {
            return new StopPlacementResult(false, "Stop placement failed: this road tile already has a stop.", null);
        }

        String nearbyTargetName = findNearbyZoneName(x, y);
        if (nearbyTargetName == null) {
            return new StopPlacementResult(false, "Stop placement failed: stop must be next to a city or facility.", null);
        }

        if (stops == null) {
            stops = new ArrayList<>();
        }
        int stopId = nextStopId++;
        Stop stop = new Stop(stopId, x, y, "Stop " + stopId, nearbyTargetName);
        stops.add(stop);
        return new StopPlacementResult(true, "Stop placed successfully.", stop);
    }

    public boolean hasStopAt(int x, int y) {
        if (stops == null || stops.isEmpty()) {
            return false;
        }
        for (Stop stop : stops) {
            if (stop.getGridX() == x && stop.getGridY() == y) {
                return true;
            }
        }
        return false;
    }

    private String findNearbyZoneName(int x, int y) {
        for (int dy = -STOP_ZONE_PROXIMITY; dy <= STOP_ZONE_PROXIMITY; dy++) {
            for (int dx = -STOP_ZONE_PROXIMITY; dx <= STOP_ZONE_PROXIMITY; dx++) {
                if (Math.abs(dx) + Math.abs(dy) > STOP_ZONE_PROXIMITY) {
                    continue;
                }

                int nx = x + dx;
                int ny = y + dy;
                if (!isInBounds(nx, ny)) {
                    continue;
                }

                Tile neighbour = getTile(nx, ny);
                if (neighbour instanceof CityTile) {
                    return ((CityTile) neighbour).getCity().getName();
                }
                if (neighbour instanceof FacilityTile) {
                    return ((FacilityTile) neighbour).getFacility().getName();
                }
            }
        }
        return null;
    }



    public Tile[][] getTiles() { return tiles; }
    public void setTiles(Tile[][] tiles) { this.tiles = tiles; }
    public int getWidth() { return width; }
    public void setWidth(int width) { this.width = width; }
    public int getHeight() { return height; }
    public void setHeight(int height) { this.height = height; }
    public List<City> getCities() { return cities; }
    public void setCities(List<City> cities) { this.cities = cities; }
    public List<Facility> getFacilities() { return facilities; }
    public void setFacilities(List<Facility> facilities) { this.facilities = facilities; }
    public List<Stop> getStops() { return stops; }
    public void setStops(List<Stop> stops) {
        this.stops = stops;
        this.nextStopId = 1;
        if (stops != null) {
            for (Stop stop : stops) {
                if (stop.getId() >= nextStopId) {
                    nextStopId = stop.getId() + 1;
                }
            }
        }
    }
    public List<Road> getRoads() { return roads; }
    public void setRoads(List<Road> roads) { this.roads = roads; }
}
