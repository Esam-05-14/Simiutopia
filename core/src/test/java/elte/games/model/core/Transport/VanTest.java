package elte.games.model.core.Transport;

import elte.games.enums.CargoType;
import elte.games.enums.FacilityType;
import elte.games.enums.VanType;
import elte.games.model.core.GameModel;
import elte.games.model.core.map.Facility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class VanTest {
    private Van van;
    private Van van2;


    @BeforeEach
    void setUp() {
        van = new Van(10,10, VanType.PAPER_VAN, CargoType.TIN_PAPER);
        van2 = new Van(10,10, VanType.PAPER_VAN, CargoType.PROCESSED_PAPER);

    }

    @Test
    void test_canCarryVAlid() {
        assertTrue(van.canCarry(CargoType.TIN_PAPER));
    }
    @Test
    void test_canCarryWrongCargoType() {
        assertFalse(van.canCarry(CargoType.IRON));
    }

    @Test
    void isFacilityRelatedValid() {
        Facility f = new Facility(10,"faciltiy", new ArrayList<>(), FacilityType.PAPER_FACTORY, CargoType.TIN_PAPER, CargoType.PROCESSED_PAPER,50 , 50 ,0.1f);
        van.cheatFillCargo();
        assertTrue(van.isFacilityRelated(f));
    }
    @Test
    void isFacilityRelatedNotValidType() {
        Facility f = new Facility(10,"faciltiy", new ArrayList<>(), FacilityType.PAPER_FACTORY, CargoType.IRON, CargoType.PROCESSED_PAPER,50 , 50 ,0.1f);
//        truck.cheatFillCargo();
        assertFalse(van.isFacilityRelated(f));
    }
    @Test
    void isFacilityRelatedValidCanPickup() {
        Facility f = new Facility(10,"faciltiy", new ArrayList<>(), FacilityType.PAPER_FACTORY, CargoType.PROCESSED_PAPER, CargoType.TIN_PAPER,50 , 50 ,0.1f);
        assertTrue(van.isFacilityRelated(f));
    }
    @Test
    void isFacilityRelatedValidCanDropOff() {
        Facility f = new Facility(10,"faciltiy", new ArrayList<>(), FacilityType.PAPER_FACTORY, CargoType.TIN_PAPER, CargoType.PROCESSED_PAPER,50 , 50 ,0.1f);
        van.cheatFillCargo();
        assertTrue(van.isFacilityRelated(f));
    }
    @Test
    void isFacilityRelatedValid_CannotPickup() {
        Facility f = new Facility(10,"faciltiy", new ArrayList<>(), FacilityType.PAPER_FACTORY, CargoType.PROCESSED_PAPER, CargoType.TIN_PAPER,50 , 50 ,0.1f);
        van.cheatFillCargo();
        assertFalse(van.isFacilityRelated(f));
    }
    @Test
    void isFacilityRelatedValidCannot_DropOff() {
        Facility f = new Facility(10,"faciltiy", new ArrayList<>(), FacilityType.PAPER_FACTORY, CargoType.TIN_PAPER, CargoType.PROCESSED_PAPER,50 , 50 ,0.1f);
        while(f.getCurrentOutputAmount() < f.getMaxOutputStorage()){
            f.acceptDelivery(CargoType.TIN_PAPER, 10);
            f.produce();
        }
        van2.cheatFillCargo();
        assertFalse(van2.isFacilityRelated(f));
    }
    @Test
    void isFacilityRelated_nulls() {
        Facility f = new Facility(10,"faciltiy", new ArrayList<>(), FacilityType.PAPER_FACTORY, CargoType.PROCESSED_PAPER, CargoType.TIN_PAPER,50 , 50 ,0.1f);
        Van c = new Van(10,13,VanType.PAPER_VAN, null);
        assertFalse(van.isFacilityRelated(null));
        assertFalse(c.isFacilityRelated(f));

    }
    @Test
    void interactWithFacility_nulls() {
        Facility f = new Facility(10,"faciltiy", new ArrayList<>(), FacilityType.PAPER_FACTORY, CargoType.PROCESSED_PAPER, CargoType.TIN_PAPER,50 , 50 ,0.1f);
        Van c = new Van(10,13,VanType.PAPER_VAN, null);
        c.cheatFillCargo();
        c.interactWithFacility(null , new GameModel());
        c.interactWithFacility(f, new GameModel());
        assertEquals(50, c.getCurrentCargoAmt());

    }

    @Test
    void interactWithFacility_SuccessfulDropOff() {
        // Arrange: Facility wants TIN_PAPER. Starts with 20 input, max is 100. (Room for 80)
        Facility f = new Facility(10, "Facility", new ArrayList<>(), FacilityType.PAPER_FACTORY,
            CargoType.TIN_PAPER, CargoType.PROCESSED_PAPER, 100, 100, 0.1f);

        // Truck starts full (50 TIN_PAPER)
        van.cheatFillCargo();

        // Act
        van.interactWithFacility(f, new GameModel());

        // Assert: Truck dropped off all 50. Facility input went from 20 to 70.
        assertEquals(0, van.getCurrentCargoAmt(), "Truck should be empty after drop off");
        assertEquals(70, f.getCurrentInputAmount(), "Facility should have received all 50 cargo");
    }

    @Test
    void interactWithFacility_PartialDropOff_FacilityGetsFull() {
        // Arrange: Facility wants TIN_PAPER. Starts with 20 input, max is 30. (Room for ONLY 10!)
        Facility f = new Facility(10, "Facility", new ArrayList<>(), FacilityType.PAPER_FACTORY,
            CargoType.TIN_PAPER, CargoType.PROCESSED_PAPER, 30, 50, 0.1f);

        // Truck starts full (50 TIN_PAPER)
        van.cheatFillCargo();

        // Act
        van.interactWithFacility(f, new GameModel());

        // Assert: Truck dropped off 10. It keeps the remaining 40. Facility caps at 30.
        assertEquals(40, van.getCurrentCargoAmt(), "Truck should keep remaining cargo if facility is full");
        assertEquals(30, f.getCurrentInputAmount(), "Facility should cap at its max input storage");
    }

    @Test
    void interactWithFacility_SuccessfulPickUp() {
        // Arrange: Facility produces PROCESSED_PAPER. Starts with 20 output.
        Facility f = new Facility(10, "Facility", new ArrayList<>(), FacilityType.PAPER_FACTORY,
            CargoType.TIN_PAPER, CargoType.PROCESSED_PAPER, 50, 50, 0.1f);

        // truck2 wants PROCESSED_PAPER and starts empty (0)

        // Act
        van2.interactWithFacility(f, new GameModel());

        // Assert: Truck picked up all 20. Facility output is now 0.
        assertEquals(20, van2.getCurrentCargoAmt(), "Truck should pick up the 20 available cargo");
        assertEquals(0, f.getCurrentOutputAmount(), "Facility output should be empty after pickup");
    }

    @Test
    void interactWithFacility_PartialPickUp_TruckGetsFull() {
        // Arrange: Facility produces PROCESSED_PAPER. Max is 100.
        Facility f = new Facility(10, "Facility", new ArrayList<>(), FacilityType.PAPER_FACTORY,
            CargoType.TIN_PAPER, CargoType.PROCESSED_PAPER, 100, 100, 0.1f);

        // Force the facility to produce until it has 80 output cargo
        while (f.getCurrentOutputAmount() < 80) {
            f.acceptDelivery(CargoType.TIN_PAPER, 10);
            f.produce();
        }

        // van2 wants PROCESSED_PAPER. It starts empty (0) and has a max capacity of 25.

        // Act
        van2.interactWithFacility(f , new GameModel());

        // Assert: Van hits its max capacity of 50. Facility still has 30 leftover (80 - 50).
        assertEquals(25, van2.getCurrentCargoAmt(), "Truck should cap at its max capacity");
        assertEquals(55, f.getCurrentOutputAmount(), "Facility should retain the leftover cargo");
    }
}
