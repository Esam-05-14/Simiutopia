package elte.games.model.core.map;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MapGeneratorTest {

    @Test
    void generateCreatesMapWithExpectedDimensionsAndNoNullTiles() {
        MapGenerator generator = new MapGenerator(12345L, "simplex");

        Map map = generator.generate(80, 60);

        assertEquals(80, map.getWidth());
        assertEquals(60, map.getHeight());
        assertNotNull(map.getTiles());
        assertEquals(60, map.getTiles().length);

        for (int y = 0; y < map.getHeight(); y++) {
            assertEquals(80, map.getTiles()[y].length);
            for (int x = 0; x < map.getWidth(); x++) {
                Tile tile = map.getTile(x, y);
                assertNotNull(tile, "Tile at (" + x + "," + y + ") should not be null");
                assertEquals(x, tile.getGridX());
                assertEquals(y, tile.getGridY());
            }
        }
    }
}
