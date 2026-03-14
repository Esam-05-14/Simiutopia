package elte.games.model.core.map;

import elte.games.model.core.enums.BridgeType;

public class BridgeTile extends Tile {
    private BridgeType bridgeType;
    private float maxSpeed;
    private int length;

    public BridgeTile(int gridX, int gridY, elte.games.model.core.enums.BridgeType bridgeType, float maxSpeed, int length) {
        super(gridX, gridY, elte.games.model.core.enums.TileType.BRIDGE);
        this.bridgeType = bridgeType;
        this.maxSpeed = maxSpeed;
        this.length = length;
    }

    @Override public boolean isBuildable() { return false; }
    @Override public int getBuildCost() { return 0; }


    public BridgeType getBridgeType() { return bridgeType; }
    public void setBridgeType(BridgeType bridgeType) { this.bridgeType = bridgeType; }
    public float getMaxSpeed() { return maxSpeed; }
    public void setMaxSpeed(float maxSpeed) { this.maxSpeed = maxSpeed; }
    public int getLength() { return length; }
    public void setLength(int length) { this.length = length; }
}
