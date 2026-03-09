package elte.games.model.core;

import java.util.List;
import java.util.ArrayList;

import elte.games.model.core.Transport.Vehicle;
import elte.games.model.core.Transport.Route;

public class VehicleShop {

    private List<Vehicle> available;

    public VehicleShop() {
        this.available = new ArrayList<>();
    }

    public List<Vehicle> showVehicles() {
        // TODO: return available vehicles for purchase
        return available;
    }

    public Vehicle buyVehicle(String type, Route route) {
        // TODO: create a vehicle of given type and assign it to a route
        return null;
    }

    public long sellVehicle(long id) {
        // TODO: remove vehicle by id and return sell price
        return 0;
    }

    public long getPrice(String type) {
        // TODO: return price of vehicle type
        return 0;
    }

    public List<Vehicle> getAvailableVehicles() {
        return available;
    }

    public void setAvailableVehicles(List<Vehicle> available) {
        this.available = available;
    }
}


