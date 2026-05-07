package elte.games.model.core.map;

import elte.games.enums.BridgeType;
import elte.games.enums.TileType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TileRulesTest {

    @Test
    void grassIsBuildableAndHasBuildCost() {
        GrassTile grass = new GrassTile(2, 3);

        assertTrue(grass.isBuildable());
        assertEquals(10, grass.getBuildCost());
        assertEquals(TileType.GRASS, grass.getType());
    }

    @Test
    void waterIsNotBuildableAndBridgeabilityDependsOnDepth() {
        WaterTile shallow = new WaterTile(1, 1, false);
        WaterTile deep = new WaterTile(2, 1, true);

        assertFalse(shallow.isBuildable());
        assertEquals(0, shallow.getBuildCost());
        assertTrue(shallow.isBridgeable());
        assertFalse(deep.isBridgeable());
    }

    @Test
    void roadIsNotBuildableAndUsesDefaultSpeedLimit() {
        RoadTile road = new RoadTile(4, 4);

        assertFalse(road.isBuildable());
        assertEquals(0, road.getBuildCost());
        assertEquals(50.0f, road.getSpeedLimit());
        assertEquals(TileType.ROAD, road.getType());
    }

    @Test
    void bridgeHasBridgeTypeOrientationAndBridgeTileType() {
        BridgeTile bridge = new BridgeTile(5, 5, BridgeType.CONCRETE, false);

        assertEquals(TileType.BRIDGE, bridge.getType());
        assertEquals(BridgeType.CONCRETE, bridge.getBridgeType());
        assertFalse(bridge.isHorizontal());
        assertEquals(40.0f, bridge.getSpeedLimit());
    }

    @Test
    void forestBecomesBuildableOnlyAfterClearing() {
        ForestTile forest = new ForestTile(3, 3);

        assertFalse(forest.isBuildable());
        assertEquals(50, forest.getBuildCost());

        forest.clear();

        assertTrue(forest.isBuildable());
        assertTrue(forest.isCleared());
    }
}
