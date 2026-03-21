package elte.games.view;

import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.GL20;
import elte.games.model.core.GameModel;

public class GameScreen implements Screen {
    private GameModel model;
    private WorldRenderer renderer;
    private GameHUD hud;
    private MinimapRenderer minimap;
    private InputHandler inputHandler;

    public GameScreen(GameModel model) {
        this.model = model;
        this.renderer = new WorldRenderer();
        this.hud = new GameHUD();
        this.minimap = new MinimapRenderer();

        // UPDATED: Now passing the renderer and the model to the InputHandler
        this.inputHandler = new InputHandler(renderer, model);
    }

    @Override
    public void show() {
        InputMultiplexer multiplexer = new InputMultiplexer();

        multiplexer.addProcessor(hud.getStage());
        multiplexer.addProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if(keycode == Input.Keys.ESCAPE){
                    hud.togglePauseMenu();
                    return true;
                }
                return false;
            }
        });
        multiplexer.addProcessor(inputHandler);

        Gdx.input.setInputProcessor(multiplexer);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.1f,0.1f,0.15f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        model.update(delta);

        renderer.render(model, delta);
        minimap.renderMinimap(renderer.getBatch());
        hud.render();
    }

    @Override
    public void resize(int width, int height) {
        renderer.resize(width, height);
        hud.resize(width, height);
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        renderer.dispose();
        hud.dispose();
        minimap.dispose();
    }
}
