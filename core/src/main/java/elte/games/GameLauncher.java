package elte.games;

import com.badlogic.gdx.Game;
import elte.games.model.core.GameModel;
import elte.games.view.GameScreen;
import elte.games.view.MainMenuScreen;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class GameLauncher extends Game {
    @Override
    public void create() {
//        System.out.println("Hello Guys");
        GameModel testModel = new GameModel();
        setScreen(new MainMenuScreen());
//        setScreen(new GameScreen(testModel));
    }
    @Override
    public void render() {
        // CRITICAL: Tells LibGDX to render the active screen
        super.render();
    }

    @Override
    public void dispose() {
        if (getScreen() != null) {
            getScreen().dispose();
        }
    }

}
