package elte.games.model.core.map;

public class MapGenerator {
    private long seed;
    private String algorithm;


    public MapGenerator(long seed, String algorithm) {
        this.seed = seed;
        this.algorithm = algorithm;
    }

    public Tile[][] generate(int w, int h) {
        Tile[][] newGrid = new Tile[w][h];

        // Step 1: Fill the entire board with a base layer of Grass
        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                newGrid[x][y] = new GrassTile(x, y);
            }
        }

        // TODO: Step 2: Use the 'seed' to randomly place WaterTiles (Rivers/Lakes)
        // TODO: Step 3: Use the 'seed' to randomly place ForestTiles

        return newGrid;
    }
    public void setSeed(long s) { this.seed = s; }
    public void placeRoads() { }
    public void placeCities(int n) { }


    public long getSeed() { return seed; }
    public String getAlgorithm() { return algorithm; }
    public void setAlgorithm(String algorithm) { this.algorithm = algorithm; }
}
