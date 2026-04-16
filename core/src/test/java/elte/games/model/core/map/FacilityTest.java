package elte.games.model.core.map;

import elte.games.model.core.enums.CargoType;
import elte.games.model.core.enums.FacilityType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class FacilityTest {

    private Facility factory;

    @BeforeEach
    void setUp() {

        factory = new Facility(1, "Test Paper Plant", new ArrayList<>(),
            FacilityType.PAPER_FACTORY, CargoType.TIN_PAPER, CargoType.PROCESSED_PAPER,
            50, 50, 1.0f);
    }

    @Test
    void update() {

    }

    @Test
    void testProduce_ConsumesAndCreates() {

        factory.produce();

        // Assert: Input drops by 1, Output rises by 1, and timer resets
        assertEquals(19, factory.getCurrentInputAmount(), "Should consume 1 raw material");
        assertEquals(21, factory.getCurrentOutputAmount(), "Should produce 1 finished good");
        assertEquals(0f, factory.getProductionTimer(), "Timer should be reset to 0");
    }

    @Test
    void testProduce_FailsIfOutputIsFull() {
        // Arrange: Artificially fill the output warehouse to the max (50)
        while (factory.getCurrentOutputAmount() < factory.getMaxOutputStorage()) {
            factory.acceptDelivery(CargoType.TIN_PAPER, 10);
            factory.produce();
        }

        // Record input before trying to produce again
        int inputBefore = factory.getCurrentInputAmount();

        // Act: Try to produce one more time
        factory.produce();

        // Assert: Nothing should happen because output is full!
        assertEquals(50, factory.getCurrentOutputAmount(), "Output should not exceed max storage");
        assertEquals(inputBefore, factory.getCurrentInputAmount(), "Input should not be consumed if output is full");
    }

    @Test
    void testAcceptDelivery_ValidCargo() {
        // Act: Try to drop off 10 TIN_PAPER
        int accepted = factory.acceptDelivery(CargoType.TIN_PAPER, 10);

        // Assert: It should accept all 10, and input should go from 20 to 30
        assertEquals(10, accepted);
        assertEquals(30, factory.getCurrentInputAmount());
    }

    @Test
    void testAcceptDelivery_WrongCargo() {
        // Act: Try to drop off IRON at a Paper Factory
        int accepted = factory.acceptDelivery(CargoType.IRON, 10);

        // Assert: It should reject it completely (0 accepted), and input stays at 20
        assertEquals(0, accepted, "Factory should reject wrong cargo type");
        assertEquals(20, factory.getCurrentInputAmount());
    }

    @Test
    void testAcceptDelivery_OverflowHandling() {
        // Arrange: Max storage is 50. Starting is 20. Space left is 30.
        // Act: Try to shove 100 items in!
        int accepted = factory.acceptDelivery(CargoType.TIN_PAPER, 100);

        // Assert: It should only accept 30, and cap the inventory at 50.
        assertEquals(30, accepted, "Factory should only accept what fits");
        assertEquals(50, factory.getCurrentInputAmount(), "Storage should be capped at max limit");
    }

    @Test
    void testProvideCargo_ValidRequest() {
        // Act: Truck asks for 5 PROCESSED_PAPER. (Factory starts with 20)
        int given = factory.provideCargo(CargoType.PROCESSED_PAPER, 5);

        // Assert: Truck gets 5, factory goes down to 15
        assertEquals(5, given);
        assertEquals(15, factory.getCurrentOutputAmount());
    }

    @Test
    void testProvideCargo_AsksForMoreThanAvailable() {
        // Act: Truck asks for 100 PROCESSED_PAPER, but factory only has 20!
        int given = factory.provideCargo(CargoType.PROCESSED_PAPER, 100);

        // Assert: Truck only gets 20, and factory empties out to 0
        assertEquals(20, given, "Factory can only give what it has");
        assertEquals(0, factory.getCurrentOutputAmount(), "Output should be completely empty");
    }

}
