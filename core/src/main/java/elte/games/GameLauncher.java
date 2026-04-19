package elte.games;

import com.badlogic.gdx.Game;
import elte.games.view.MainMenuScreen;

public class GameLauncher extends Game {

    @Override
    public void create() {
        this.setScreen(new MainMenuScreen(this));
    }

    @Override
    public void render() {
        super.render();
    }

    @Override
    public void dispose() {
        super.dispose();
    }
}
