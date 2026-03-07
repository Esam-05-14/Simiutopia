package elte.games.view;

import com.badlogic.gdx.Screen;
import elte.games.model.core.GameModel;

public class GameScreen implements Screen {
    private GameModel model;
    private WorldRenderer renderer;
    private GameHUD hud;
    private MinimapRenderer minimap;

    public GameScreen(GameModel model) {
        this.model = model;
        this.renderer = new WorldRenderer();
        this.hud = new GameHUD();
        this.minimap = new MinimapRenderer();
    }

    @Override
    public void show() {

    }

    @Override
    public void render(float delta) {
        // 1. Update Game Logic (Time, Vehicles, Economy)
        // model.update(delta);

        // 2. Draw the 2.5D Map and Vehicles
        renderer.render(model, delta);

        // 3. Draw the Minimap overlay
        minimap.renderMinimap(renderer.getBatch());

        // 4. Draw the UI (Money, Buttons) on top of everything
        hud.render();
    }

    @Override
    public void resize(int width, int height) {
        renderer.resize(width, height);
        hud.resize(width, height);
    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void hide() {

    }

    @Override
    public void dispose() {
        renderer.dispose();
        hud.dispose();
        minimap.dispose();
    }
}
