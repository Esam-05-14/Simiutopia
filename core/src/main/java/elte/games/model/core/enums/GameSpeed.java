package elte.games.model.core.enums;

public enum GameSpeed {
    PAUSED(0f),
    NORMAL(1f),
    FAST(2f),       // 2x speed
    VERY_FAST(4f);  // 4x speed

    public final float multiplier;
    GameSpeed(float multiplier) {
        this.multiplier = multiplier;
    }
}
