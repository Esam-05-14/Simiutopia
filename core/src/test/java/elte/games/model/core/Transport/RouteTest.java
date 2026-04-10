package elte.games.model.core.Transport;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RouteTest {

    private Route route;
    private Stop stopA;
    private Stop stopB;
    private Stop stopC;

    @BeforeEach
    void setUp() {
        route = new Route("Test Route");
        stopA = new Stop(1, 5, 5, "Stop A", "Factory A");
        stopB = new Stop(2, 10, 10, "Stop B", "Factory B");
        stopC = new Stop(3, 15, 15, "Stop C", "Factory C");
    }

    @Test
    void newRouteHasZeroStops() {
        assertEquals(0, route.getStopCount());
    }

    @Test
    void addStopIncreasesCount() {
        route.addStop(stopA);
        assertEquals(1, route.getStopCount());
        route.addStop(stopB);
        assertEquals(2, route.getStopCount());
    }

    @Test
    void getStopReturnsByIndex() {
        route.addStop(stopA);
        route.addStop(stopB);
        assertSame(stopA, route.getStop(0));
        assertSame(stopB, route.getStop(1));
    }

    @Test
    void getStopWrapsAroundCircularly() {
        route.addStop(stopA);
        route.addStop(stopB);
        assertSame(stopA, route.getStop(2));
        assertSame(stopB, route.getStop(3));
    }

    @Test
    void getStopOnEmptyRouteReturnsNull() {
        assertNull(route.getStop(0));
    }

    @Test
    void getNextStopCyclesThroughStops() {
        route.addStop(stopA);
        route.addStop(stopB);
        route.addStop(stopC);

        // getNextStop starts at index 0 and increments before returning
        Stop first = route.getNextStop();   // index becomes 1
        Stop second = route.getNextStop();  // index becomes 2
        Stop third = route.getNextStop();   // index wraps to 0

        assertSame(stopB, first);
        assertSame(stopC, second);
        assertSame(stopA, third);
    }

    @Test
    void removeStopDecreasesCount() {
        route.addStop(stopA);
        route.addStop(stopB);
        route.removeStop(stopA);
        assertEquals(1, route.getStopCount());
        assertSame(stopB, route.getStop(0));
    }

    @Test
    void routePreservesInsertionOrder() {
        route.addStop(stopC);
        route.addStop(stopA);
        route.addStop(stopB);
        assertSame(stopC, route.getStop(0));
        assertSame(stopA, route.getStop(1));
        assertSame(stopB, route.getStop(2));
    }

    @Test
    void routeNameIsPreserved() {
        assertEquals("Test Route", route.getName());
    }

    @Test
    void sameStopCanBeAddedMultipleTimes() {
        route.addStop(stopA);
        route.addStop(stopB);
        route.addStop(stopA);
        assertEquals(3, route.getStopCount());
        assertSame(stopA, route.getStop(0));
        assertSame(stopB, route.getStop(1));
        assertSame(stopA, route.getStop(2));
    }
}
