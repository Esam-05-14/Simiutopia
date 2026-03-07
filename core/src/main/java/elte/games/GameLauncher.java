package elte.games;

import com.badlogic.gdx.Game;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class GameLauncher extends Game {
    @Override
    public void create() {
        System.out.println("Hello Guys");
        setScreen(new FirstScreen());
    }
}
