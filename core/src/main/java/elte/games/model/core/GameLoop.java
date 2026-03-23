package elte.games.model.core;
import elte.games.model.core.enums.GameSpeed;

public class GameLoop {

    private boolean isPaused;
    private GameSpeed gameSpeed;
    private GameModel model;

    public GameLoop(GameModel model) {
        this.model = model;
        this.gameSpeed = GameSpeed.NORMAL;
        this.isPaused = false;
    }

    public void update(float delta) {
        if (isPaused) {
            return;
        }


        // advance game time
        float scaledDelta = delta * gameSpeed.multiplier;
        // update vehicles
        // update routes
        // handle economy updates
        model.update(scaledDelta);
    }

    public void setSpeed(GameSpeed speed) {
        this.gameSpeed = speed;
    }

    public void togglePause() {
        this.isPaused = !this.isPaused;
    }

    public boolean isRunning() {
        return !isPaused;
    }

    public GameSpeed getGameSpeed() {
        return gameSpeed;
    }

    public GameModel getModel() {
        return model;
    }
}

