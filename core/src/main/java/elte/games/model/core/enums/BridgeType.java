package elte.games.model.core.enums;

public enum BridgeType {
    WOODEN(500, 20, 30f),      // Cheap, max 2 tiles long, slow speed
    CONCRETE(1500, 40, 60f),   // Medium cost, max 4 tiles long, medium speed
    SUSPENSION(5000, 80, 100f); // Very expensive, max 8 tiles long, fast speed

    private final int costPerTile;
    private final int maxDistance;
    private final float speedLimit;

    BridgeType(int costPerTile, int maxDistance, float speedLimit) {
        this.costPerTile = costPerTile;
        this.maxDistance = maxDistance;
        this.speedLimit = speedLimit;
    }

    public int getCostPerTile() {
        return costPerTile;
    }

    public int getMaxDistance() {
        return maxDistance;
    }

    public float getSpeedLimit() {
        return speedLimit;
    }
}
