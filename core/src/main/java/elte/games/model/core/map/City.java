package elte.games.model.core.map;

import elte.games.enums.CargoType;

public class City extends Zone {
    private int population;
    private int waitingPassengers;
    private float growthRate;
    private float passengerTimer = 0f;


    // Inside City.java
    public City(int id, String name, java.util.List<Tile> tiles) {
        super(id, name, tiles);
        this.population = 100; // Give it a starter population!
        this.waitingPassengers = 0;
    }

    @Override
    public void update(float delta) {
        passengerTimer += delta;
        // Generate new passengers every 5 in-game seconds
        if (passengerTimer >= 5.0f) {
            generatePassengers();
            passengerTimer = 0f;
        }
    }

    public void generatePassengers() {
        // e.g., 10% of the population decides to go to the bus stop
        int newPassengers = Math.max(1, population / 10);
        waitingPassengers += newPassengers;
    }


    public int providePassengers(int spaceLeft) {
        // The city gives whatever is smaller: the waiting line, or the empty seats
        int boarding = Math.min(waitingPassengers, spaceLeft);
        waitingPassengers -= boarding;
        return boarding;
    }

    public void acceptPassengers(int amount) {
        // Passengers drop off! Let's reward the player by making the city grow slightly
        population += amount / 2;
    }





    public int getPopulation() { return population; }
    public void setPopulation(int population) { this.population = population; }
    public int getWaitingPassengers() { return waitingPassengers; }
    public void setWaitingPassengers(int waitingPassengers) { this.waitingPassengers = waitingPassengers; }
    public float getGrowthRate() { return growthRate; }
    public void setGrowthRate(float growthRate) { this.growthRate = growthRate; }
}
