package elte.games.view;

import com.badlogic.gdx.math.Vector2;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IsoMathTest {

    @Test
    void gridToIsoUsesCurrentProjectionFormula() {
        Vector2 iso = IsoMath.gridToIso(3f, 2f);

        assertEquals(66f, iso.x, 0.0001f);
        assertEquals(165f, iso.y, 0.0001f);
    }

    @Test
    void worldToGridFloorPreservesInputHandlerPickingFormula() {
        Vector2 world = IsoMath.gridToIso(4.8f, 2.2f);

        Vector2 grid = IsoMath.worldToGridFloor(world.x, world.y + 33f, 0f, 33f);

        assertEquals(4f, grid.x, 0.0001f);
        assertEquals(2f, grid.y, 0.0001f);
    }

    @Test
    void worldToGridRoundedTileCenterPreservesRendererIsoToGridFormula() {
        Vector2 world = IsoMath.gridToIso(5.4f, 3.6f);

        Vector2 grid = IsoMath.worldToGridRoundedTileCenter(
            world.x + IsoMath.TILE_WIDTH / 2f,
            world.y + IsoMath.TILE_HEIGHT / 2f
        );

        assertEquals(5f, grid.x, 0.0001f);
        assertEquals(4f, grid.y, 0.0001f);
    }

    @Test
    void visibleTileBoundsClampsToMapDimensions() {
        IsoMath.TileBounds bounds = IsoMath.visibleTileBounds(
            IsoMath.gridToIso(-5f, -5f),
            IsoMath.gridToIso(20f, -5f),
            IsoMath.gridToIso(-5f, 25f),
            IsoMath.gridToIso(20f, 25f),
            10,
            12,
            0
        );

        assertEquals(0, bounds.minX);
        assertEquals(9, bounds.maxX);
        assertEquals(0, bounds.minY);
        assertEquals(11, bounds.maxY);
    }

    @Test
    void visibleTileBoundsExpandsByConfiguredMargin() {
        IsoMath.TileBounds bounds = IsoMath.visibleTileBounds(
            IsoMath.gridToIso(10f, 20f),
            IsoMath.gridToIso(15f, 20f),
            IsoMath.gridToIso(10f, 24f),
            IsoMath.gridToIso(15f, 24f),
            100,
            100,
            2
        );

        assertEquals(8, bounds.minX);
        assertEquals(17, bounds.maxX);
        assertEquals(18, bounds.minY);
        assertEquals(26, bounds.maxY);
    }
}
