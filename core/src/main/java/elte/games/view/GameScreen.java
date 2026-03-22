package elte.games.view;

import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.GL20;
import elte.games.model.core.GameLoop;
import elte.games.model.core.GameModel;

public class GameScreen implements Screen {
    private GameModel model;
    private WorldRenderer renderer;
    private GameHUD hud;
    private MinimapRenderer minimap;
    private InputHandler inputHandler;
    private GameLoop gameLoop;


    public GameScreen(GameModel model) {
        this.model = model;
        this.renderer = new WorldRenderer();
        this.minimap = new MinimapRenderer();
        this.gameLoop = new GameLoop(model);

        this.inputHandler = new InputHandler(renderer.getCamera(), model.getMap());
        this.hud = new GameHUD(gameLoop, inputHandler);

    }

    @Override
    public void show() {
        // Creates a list of input receivers
        InputMultiplexer multiplexer = new InputMultiplexer();

        // Order matters! The UI gets the click first. If the UI doesn't use it,
        // it passes the click down to the camera handler.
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
        // 1. Update Game Logic (Time, Vehicles, Economy)
        gameLoop.update(delta);

        String currentTimeText = model
            .getTime().getFormattedDate();
        hud.updateDateLabel(currentTimeText);
        Gdx.gl.glClearColor(0.1f,0.1f,0.15f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);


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
