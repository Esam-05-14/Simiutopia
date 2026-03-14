package elte.games.model.core.map;

import elte.games.model.core.enums.CargoType;

public class City extends Zone {
    private int population;
    private int waitingPassengers;
    private float growthRate;

    // Inside City.java
    public City(int id, String name, java.util.List<Tile> tiles) {
        super(id, name, tiles);
    }

    @Override public void update(float delta) { }
    public void acceptCargo(CargoType type, int amt) { }
    public void generatePassengers() { }
    public void grow() { }


    public int getPopulation() { return population; }
    public void setPopulation(int population) { this.population = population; }
    public int getWaitingPassengers() { return waitingPassengers; }
    public void setWaitingPassengers(int waitingPassengers) { this.waitingPassengers = waitingPassengers; }
    public float getGrowthRate() { return growthRate; }
    public void setGrowthRate(float growthRate) { this.growthRate = growthRate; }
}
