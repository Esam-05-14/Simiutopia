package elte.games.model.core.Transport;

import com.badlogic.gdx.math.Vector2;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VehicleMovementPathTest {

    @Test
    void straightPathSamplesLinearPositionAndTangent() {
        VehicleMovementPath path = VehicleMovementPath.fromTilePath(0, 0, List.of(
            new Vector2(1, 0),
            new Vector2(2, 0)
        ));

        VehicleMovementPath.Sample midpoint = path.sample(1.0f);

        assertEquals(2.0f, path.getLength(), 0.0001f);
        assertEquals(1.0f, midpoint.getPosition().x, 0.0001f);
        assertEquals(0.0f, midpoint.getPosition().y, 0.0001f);
        assertEquals(1.0f, midpoint.getTangent().x, 0.0001f);
        assertEquals(0.0f, midpoint.getTangent().y, 0.0001f);
        assertEquals(1.0f, midpoint.getSpeedScale(), 0.0001f);
    }

    @Test
    void turnPathProducesDiagonalTangentInsideCorner() {
        VehicleMovementPath path = VehicleMovementPath.fromTilePath(0, 0, List.of(
            new Vector2(1, 0),
            new Vector2(1, 1)
        ));

        VehicleMovementPath.Waypoint cornerWaypoint = path.getWaypoint(1);
        VehicleMovementPath.Sample cornerSample = path.sample(cornerWaypoint.getDistance());

        assertEquals(1, cornerWaypoint.getX());
        assertEquals(0, cornerWaypoint.getY());
        assertTrue(cornerSample.getPosition().x >= 0.62f && cornerSample.getPosition().x <= 1.0f);
        assertTrue(cornerSample.getPosition().y >= 0.0f && cornerSample.getPosition().y <= 0.38f);
        assertTrue(cornerSample.getTangent().x > 0.15f);
        assertTrue(cornerSample.getTangent().y > 0.15f);
        assertTrue(cornerSample.getSpeedScale() < 1.0f);
    }

    @Test
    void lookAheadReturnsTurnSpeedBeforeCorner() {
        VehicleMovementPath path = VehicleMovementPath.fromTilePath(0, 0, List.of(
            new Vector2(1, 0),
            new Vector2(1, 1)
        ));

        float currentOnlySpeedScale = path.getMinimumSpeedScale(0.0f, 0.0f);
        float lookAheadSpeedScale = path.getMinimumSpeedScale(0.0f, 1.0f);

        assertEquals(1.0f, currentOnlySpeedScale, 0.0001f);
        assertTrue(lookAheadSpeedScale < currentOnlySpeedScale);
    }
}
