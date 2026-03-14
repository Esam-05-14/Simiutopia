package elte.games.model.core.map;

public class CityTile extends Tile {
    private City city;

    public CityTile(int gridX, int gridY, City city) {
        super(gridX, gridY, elte.games.model.core.enums.TileType.CITY);
        this.city = city;
    }

    @Override public boolean isBuildable() { return false; }
    @Override public int getBuildCost() { return 0; }
    public City getCity() { return city; }


    public void setCity(City city) { this.city = city; }
}
