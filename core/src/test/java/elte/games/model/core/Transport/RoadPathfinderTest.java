package elte.games.model.core.Transport;

import com.badlogic.gdx.math.Vector2;
import elte.games.model.core.map.BridgeTile;
import elte.games.model.core.map.GrassTile;
import elte.games.model.core.map.Map;
import elte.games.model.core.map.Tile;
import elte.games.model.core.map.WaterTile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RoadPathfinderTest {

    private Map map;

    @BeforeEach
    void setUp() {
        map = new Map();
        map.setWidth(6);
        map.setHeight(6);

        Tile[][] tiles = new Tile[6][6];
        for (int y = 0; y < 6; y++) {
            for (int x = 0; x < 6; x++) {
                tiles[y][x] = new GrassTile(x, y);
            }
        }

        map.setTiles(tiles);
        map.setCities(new ArrayList<>());
        map.setFacilities(new ArrayList<>());
        map.setStops(new ArrayList<>());
    }

    @Test
    void findPathReturnsStepsWithoutIncludingStartTile() {
        map.addRoadByCoordinates(1, 1);
        map.addRoadByCoordinates(2, 1);
        map.addRoadByCoordinates(3, 1);

        List<Vector2> path = RoadPathfinder.findPath(map, 1, 1, 3, 1);

        assertEquals(2, path.size());
        assertEquals(new Vector2(2, 1), path.get(0));
        assertEquals(new Vector2(3, 1), path.get(1));
    }

    @Test
    void findPathReturnsEmptyWhenRoadNetworkIsDisconnected() {
        map.addRoadByCoordinates(1, 1);
        map.addRoadByCoordinates(3, 1);

        List<Vector2> path = RoadPathfinder.findPath(map, 1, 1, 3, 1);

        assertTrue(path.isEmpty());
    }

    @Test
    void findPathTreatsBridgeTilesAsDriveableRoads() {
        map.setTile(2, 1, new WaterTile(2, 1, false));
        map.addRoadByCoordinates(1, 1);
        map.addRoadByCoordinates(2, 1);
        map.addRoadByCoordinates(3, 1);

        assertInstanceOf(BridgeTile.class, map.getTile(2, 1));

        List<Vector2> path = RoadPathfinder.findPath(map, 1, 1, 3, 1);

        assertEquals(2, path.size());
        assertEquals(new Vector2(2, 1), path.get(0));
        assertEquals(new Vector2(3, 1), path.get(1));
    }
}
