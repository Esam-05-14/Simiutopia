package elte.games.model.core.map;

import elte.games.model.core.Transport.Stop;
import elte.games.model.core.Transport.Road;
import elte.games.model.core.enums.BridgeType;
import elte.games.model.core.enums.TileType;

import java.util.ArrayList;
import java.util.List;

public class Map {
    private static final float DEFAULT_ROAD_SPEED_LIMIT = 1.0f;

    private Tile[][] tiles;
    private int width;
    private int height;
    private List<City> cities = new ArrayList<>();
    private List<Facility> facilities = new ArrayList<>();
    private List<Stop> stops = new ArrayList<>();
    private List<Road> roads = new ArrayList<>();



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
            neighbours.add(getTile(x, y - 1)); // up
        }
        if (isInBounds(x + 1, y)) {
            neighbours.add(getTile(x + 1, y)); // right
        }
        if (isInBounds(x, y + 1)) {
            neighbours.add(getTile(x, y + 1)); // down
        }
        if (isInBounds(x - 1, y)) {
            neighbours.add(getTile(x - 1, y)); // left
        }

        return neighbours;
    }

    public void addRoad(Tile t) {
        if (t == null) {
            return;
        }

        int x = t.getGridX();
        int y = t.getGridY();

        if (!isInBounds(x, y)) {
            return;
        }

        Tile currentTile = getTile(x, y);

        if (currentTile == null) {
            return;
        }

        if (currentTile instanceof RoadTile) {
            return;
        }

        if (!currentTile.isBuildable()) {
            return;
        }

        tiles[y][x] = new RoadTile(x, y, DEFAULT_ROAD_SPEED_LIMIT);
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
        if (startTile == null || startTile.getType() == elte.games.model.core.enums.TileType.WATER) {
            System.out.println("FAIL: Start tile is water (or off map). Must start on land!");
            return false;
        }
        if (endTile == null || endTile.getType() == elte.games.model.core.enums.TileType.WATER) {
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
            if (midTile == null || midTile.getType() != elte.games.model.core.enums.TileType.WATER) {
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



    public Tile[][] getTiles() {
        return tiles;
    }

    public void setTiles(Tile[][] tiles) {
        this.tiles = tiles;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public List<City> getCities() {
        return cities;
    }

    public void setCities(List<City> cities) {
        this.cities = cities;
    }

    public List<Facility> getFacilities() {
        return facilities;
    }

    public void setFacilities(List<Facility> facilities) {
        this.facilities = facilities;
    }

    public List<Stop> getStops() {
        return stops;
    }

    public void setStops(List<Stop> stops) {
        this.stops = stops;
    }

    public List<Road> getRoads() {
        return roads;
    }

    public void setRoads(List<Road> roads) {
        this.roads = roads;
    }
}
