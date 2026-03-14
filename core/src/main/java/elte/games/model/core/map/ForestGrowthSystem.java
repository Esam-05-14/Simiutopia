package elte.games.model.core.map;

public class ForestGrowthSystem {
    private float growthInterval;
    private float timer;


    public void update(float delta, Map map) { }
    public void tryGrow(Tile tile) { }
    public void trySpread(Tile t, int x, int y, Map map) { }


    public float getGrowthInterval() { return growthInterval; }
    public void setGrowthInterval(float growthInterval) { this.growthInterval = growthInterval; }
    public float getTimer() { return timer; }
    public void setTimer(float timer) { this.timer = timer; }
}
