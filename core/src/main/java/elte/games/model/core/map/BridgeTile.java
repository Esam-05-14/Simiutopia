package elte.games.model.core.map;

import elte.games.model.core.enums.BridgeType;

public class BridgeTile extends RoadTile {
    private BridgeType bridgeType;
    private boolean isHorizontal;

    public BridgeTile(int gridX, int gridY, BridgeType bridgeType, boolean isHorizontal) {
        super(gridX, gridY, 40.0f); // Default speed limit for bridges
        this.bridgeType = bridgeType;
        this.isHorizontal = isHorizontal;

        this.setType(elte.games.model.core.enums.TileType.BRIDGE);
    }

    public BridgeTile(int gridX, int gridY) {
        this(gridX, gridY, BridgeType.WOODEN, true);
    }

    public BridgeType getBridgeType() { return bridgeType; }
    public void setBridgeType(BridgeType bridgeType) { this.bridgeType = bridgeType; }

    public boolean isHorizontal() {
        return isHorizontal;
    }
}
