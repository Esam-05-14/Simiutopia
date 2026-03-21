package elte.games.model.core.map;

import elte.games.model.core.enums.BridgeType;
import elte.games.model.core.enums.TileType;

public class BridgeTile extends Tile {
    private BridgeType bridgeType;
    private boolean isHorizontal;

    public BridgeTile(int gridX, int gridY, elte.games.model.core.enums.BridgeType bridgeType, boolean isHorizontal) {
        super(gridX, gridY, TileType.BRIDGE);
        this.bridgeType = bridgeType;
        this.isHorizontal = isHorizontal;
    }

    @Override public boolean isBuildable() { return false; }
    @Override public int getBuildCost() { return 0; }


    public BridgeType getBridgeType() { return bridgeType; }
    public void setBridgeType(BridgeType bridgeType) { this.bridgeType = bridgeType; }

    public boolean isHorizontal() {
        return isHorizontal;
    }
}
