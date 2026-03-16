package elte.games.view;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Game;
import elte.games.model.core.GameModel;
public class MainMenuScreen implements Screen {
    private Stage stage;
    private String worldName;
    private Skin skin;
    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage); // Directs clicks to the UI

        Table table = new Table();
        table.setFillParent(true); // Centers the table
        stage.addActor(table);
        // Inside show()
        Texture backgroundTexture = new Texture(Gdx.files.internal("ui/mainmenu3_bg.png")); // Or your custom image
        table.setBackground(new TextureRegionDrawable(new TextureRegion(backgroundTexture)));
        // TODO: Load your Skin here
         Skin skin = new Skin(Gdx.files.internal("ui/uiskin.json"));
        TextButton newGameButton = new TextButton("New Game", skin);
        TextButton loadGameButton = new TextButton("Load Game", skin);
        TextButton exitButton = new TextButton("Exit To Desktop", skin);

        newGameButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                // This code runs when "New Game" is clicked
                ((Game) Gdx.app.getApplicationListener()).setScreen(new GameScreen(new GameModel()));
            }
        });

        exitButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.app.exit();
            }
        });
// Add to table with padding for spacing
        table.add(newGameButton).fillX().uniformX().pad(10);
        table.row().pad(10, 0, 10, 0);
        table.add(loadGameButton).fillX().uniformX();
        table.row();
        table.add(exitButton).fillX().uniformX().pad(10);
    }

    @Override
    public void render(float v) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(v);
        stage.draw();

    }

    @Override
    public void resize(int i, int i1) {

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
        stage.dispose(); // Cleans up the UI stage
        if (skin != null) skin.dispose(); // Cleans up textures and fonts
    }
}
