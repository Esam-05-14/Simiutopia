package elte.games.view;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Game;
import elte.games.GameLauncher;
import elte.games.model.core.GameModel;
import elte.games.util.DebugLog;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;

public class NewGameScreen implements Screen {
    private Stage stage;
    private String worldName;
    private Skin skin; // Class variable

    private final GameLauncher mainGame;

    public NewGameScreen(GameLauncher mainGame) {
        this.mainGame = mainGame;
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        Texture backgroundTexture = new Texture(Gdx.files.internal("ui/newgamemenubg.png"));
        table.setBackground(new TextureRegionDrawable(new TextureRegion(backgroundTexture)));

        // FIX: We use the class variable 'this.skin' so it can be properly disposed later
        this.skin = new Skin(Gdx.files.internal("ui/uiskin.json"));

        Label cityNameLabel = new Label("City Name: ", this.skin);
        TextField cityNameInput = new TextField("", this.skin);
        cityNameInput.setMessageText("Enter name...");
        table.add(new Label("Create New Game", this.skin)).colspan(2).padBottom(30).row();

        TextButton mainMenuButton = new TextButton("Main Menu", this.skin);
        TextButton startGameButton = new TextButton("Start Game", this.skin);

        startGameButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                String name = !cityNameInput.getText().isEmpty() ? cityNameInput.getText() : "cityname";
                DebugLog.debug("Starting world: " + name);
                GameModel m = new GameModel();
                m.setGameName(name);
                // This successfully triggers the procedural map generation!
                ((Game) Gdx.app.getApplicationListener()).setScreen(new GameScreen(mainGame,m));
            }
        });

        mainMenuButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                ((Game) Gdx.app.getApplicationListener()).setScreen(new MainMenuScreen(mainGame));
            }
        });

        table.add(cityNameLabel).pad(10);
        table.add(cityNameInput).width(200).pad(10).row();
        table.add(mainMenuButton).width(150).pad(20);
        table.add(startGameButton).width(150).pad(20);
    }

    @Override
    public void render(float v) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(v);
        stage.draw();
    }

    @Override public void resize(int i, int i1) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        stage.dispose();
        if (skin != null) skin.dispose(); // No more memory leak!
    }
}
