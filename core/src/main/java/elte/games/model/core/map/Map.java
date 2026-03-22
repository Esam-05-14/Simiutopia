package elte.games.model.core.map;

import elte.games.model.core.Transport.Stop;
import elte.games.model.core.Transport.Road;
import elte.games.model.core.enums.Direction;

import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.List;

public class Map {
    private static final float DEFAULT_ROAD_SPEED_LIMIT = 1.0f;

    private Tile[][] tiles;
    private int width;
    private int height;
    private List<City> cities;
    private List<Facility> facilities;
    private List<Stop> stops;
    private List<Road> roads;

    private List<Vector2> previewPath = new ArrayList<>();

    public List<Vector2> getPreviewPath() { return previewPath; }
    public void setPreviewPath(List<Vector2> path) { this.previewPath = path; }

    public Tile getTile(int x, int y) {
        if (!isInBounds(x, y)) {
            return null;
        }
        return tiles[y][x];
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

    // New method for InputHandler to use grid coordinates directly
    public void addRoadByCoordinates(int x, int y) {
        if (!isInBounds(x, y)) return;

        Tile currentTile = getTile(x, y);

        if (currentTile == null) return;
        if (currentTile instanceof RoadTile) return;
        if (!currentTile.isBuildable()) return;

        RoadTile newRoad = new RoadTile(x, y, 50.0f);
        tiles[y][x] = newRoad;

        // Update the visual connections for rendering
        updateRoadConnections(x, y);
    }

    public void removeRoadByCoordinates(int x, int y) {
        if (!isInBounds(x, y)) return;

        Tile currentTile = getTile(x, y);

        // Only proceed if the tile we clicked is actually a road
        if (currentTile instanceof RoadTile) {

            // 1. Break the graph connections with the neighbors!
            if (isInBounds(x, y - 1) && getTile(x, y - 1) instanceof RoadTile) {
                ((RoadTile) getTile(x, y - 1)).getConnections().remove(Direction.SOUTH);
            }
            if (isInBounds(x, y + 1) && getTile(x, y + 1) instanceof RoadTile) {
                ((RoadTile) getTile(x, y + 1)).getConnections().remove(Direction.NORTH);
            }
            if (isInBounds(x + 1, y) && getTile(x + 1, y) instanceof RoadTile) {
                ((RoadTile) getTile(x + 1, y)).getConnections().remove(Direction.WEST);
            }
            if (isInBounds(x - 1, y) && getTile(x - 1, y) instanceof RoadTile) {
                ((RoadTile) getTile(x - 1, y)).getConnections().remove(Direction.EAST);
            }

            // 2. Remove the road and replace it with a fresh GrassTile
            tiles[y][x] = new GrassTile(x, y);
        }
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
    public void setStops(List<Stop> stops) { this.stops = stops; }
    public List<Road> getRoads() { return roads; }
    public void setRoads(List<Road> roads) { this.roads = roads; }
}
