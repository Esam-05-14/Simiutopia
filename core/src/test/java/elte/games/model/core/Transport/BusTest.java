package elte.games.model.core.Transport;

import elte.games.enums.CargoType;
import elte.games.enums.FacilityType;
import elte.games.model.core.GameModel;
import elte.games.model.core.map.City;
import elte.games.model.core.map.Facility;
import elte.games.model.core.map.Tile;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class BusTest {

    @Test
    void busOnlyCarriesPassengers() {
        Bus bus = new Bus(1, 1);

        assertTrue(bus.canCarry(CargoType.PASSENGERS));
        assertFalse(bus.canCarry(CargoType.WOOD));
    }

    @Test
    void busIsRelatedToCitiesButNotFacilities() {
        Bus bus = new Bus(1, 1);
        City city = new City(1, "Test City", new ArrayList<>());
        Facility facility = new Facility(1, "Factory", new ArrayList<>(),
            FacilityType.PAPER_FACTORY, CargoType.WOOD, CargoType.TIN_PAPER, 10, 10, 1f);

        assertTrue(bus.isCityRelated(city));
        assertFalse(bus.isFacilityRelated(facility));
    }

    @Test
    void loadPassengersIsClampedToCapacity() {
        Bus bus = new Bus(1, 1);

        bus.loadPassengers(100);

        assertEquals(bus.getMaxPassengers(), bus.getPassengerCount());
        assertEquals(1.0f, bus.getOccupancy());
    }

    @Test
    void unloadPassengersDoesNotGoBelowZero() {
        Bus bus = new Bus(1, 1);
        bus.loadPassengers(5);

        bus.unloadPassengers(20);

        assertEquals(0, bus.getPassengerCount());
    }

    @Test
    void interactWithCityDropsOffExistingPassengersAndBoardsWaitingPassengers() {
        Bus bus = new Bus(1, 1);
        bus.loadPassengers(20);

        City city = new City(1, "Central", new ArrayList<Tile>());
        city.setPopulation(100);
        city.setWaitingPassengers(50);

        bus.interactWithCity(city, new GameModel());

        assertEquals(110, city.getPopulation(), "Dropped-off passengers should grow the city");
        assertEquals(40, bus.getPassengerCount(), "Bus should board up to capacity after unloading");
        assertEquals(10, city.getWaitingPassengers(), "City should keep passengers that could not board");
    }
}
