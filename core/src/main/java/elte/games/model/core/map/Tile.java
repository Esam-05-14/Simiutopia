package elte.games.model.core.map;

import elte.games.model.core.Transport.Route;
import elte.games.model.core.enums.TileType;

import java.util.ArrayList;
import java.util.List;

public abstract class Tile {
    private int gridX;
    private int gridY;
    private TileType type;
    private List<Route> adjRoutes;

    public Tile(int gridX, int gridY, TileType type) {
        this.gridX = gridX;
        this.gridY = gridY;
        this.type = type;
        this.adjRoutes = new ArrayList<>();
    }

    public abstract boolean isBuildable();
    public abstract int getBuildCost();

    public TileType getType() {
        return type;
    }

    public List<Tile> getNeighbours(Map map) {
        List<Tile> neighbours = new ArrayList<>();

        if (map == null) {
            return neighbours;
        }

        int x = this.gridX;
        int y = this.gridY;

        if (map.isInBounds(x, y - 1)) {
            neighbours.add(map.getTile(x, y - 1)); // up
        }
        if (map.isInBounds(x + 1, y)) {
            neighbours.add(map.getTile(x + 1, y)); // right
        }
        if (map.isInBounds(x, y + 1)) {
            neighbours.add(map.getTile(x, y + 1)); // down
        }
        if (map.isInBounds(x - 1, y)) {
            neighbours.add(map.getTile(x - 1, y)); // left
        }

        return neighbours;
    }

    public int getGridX() {
        return gridX;
    }

    public void setGridX(int gridX) {
        this.gridX = gridX;
    }

    public int getGridY() {
        return gridY;
    }

    public void setGridY(int gridY) {
        this.gridY = gridY;
    }

    public void setType(TileType type) {
        this.type = type;
    }

    public List<Route> getAdjRoutes() {
        return adjRoutes;
    }

    public void setAdjRoutes(List<Route> adjRoutes) {
        this.adjRoutes = adjRoutes;
    }
}
