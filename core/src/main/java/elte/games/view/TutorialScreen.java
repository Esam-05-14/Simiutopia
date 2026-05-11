package elte.games.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import elte.games.GameLauncher;

public class TutorialScreen implements Screen {
    private static final String TUTORIAL_TEXT =
        "Welcome to SimiUtopia\n\n"
            + "Your goal is to build a transport network between cities and facilities, buy vehicles, create routes, and keep your company financially alive.\n\n"
            + "1. Starting the Game\n"
            + "Choose New Game from the main menu. Enter a name for your city, then the game will generate a new map with terrain, roads, water, forests, cities, and facilities.\n\n"
            + "2. Moving Around\n"
            + "Drag the map to move the camera.\n"
            + "Use the mouse wheel to zoom in and out.\n"
            + "You can also click the minimap in the bottom-left corner to quickly move the camera to another area.\n\n"
            + "3. Building Roads\n"
            + "Click Build Road to enter road-building mode.\n"
            + "Click the first tile, then choose the second tile to build a path.\n"
            + "Roads cost money for every tile built.\n"
            + "Normal roads cannot be built on water.\n\n"
            + "4. Building Bridges\n"
            + "Use the bridge type dropdown to choose Wooden, Concrete, or Metal.\n"
            + "Then click Build Bridge and select a straight path across water.\n"
            + "Bridges must start and end on land and must cross a valid water span.\n"
            + "Stronger bridge types cost more but can cross longer distances.\n\n"
            + "5. Placing Stops\n"
            + "Click Assign Stop, then click a road or bridge tile next to a city or facility.\n"
            + "Stops are needed before you can create routes.\n"
            + "A stop cannot be placed on empty terrain, water, or a road that is not near a city or facility.\n\n"
            + "6. Creating Routes\n"
            + "Click Assign Route.\n"
            + "First, give your route a name.\n"
            + "Then select at least two stops in the order you want vehicles to visit them.\n"
            + "If you click the same stop twice, the game will show a warning and will not add a duplicate stop.\n"
            + "After confirming, the route becomes available in the vehicle shop.\n\n"
            + "7. Buying Vehicles\n"
            + "Click Buy Vehicle to open the dealership.\n"
            + "Choose the vehicle type, level, cargo type if needed, and route.\n"
            + "Vehicles cost money and require a valid route.\n"
            + "If the route is disconnected or the first stop is occupied, the vehicle cannot be created.\n\n"
            + "Vehicle types:\n"
            + "- Bus: transports passengers between cities.\n"
            + "- Truck: transports cargo and starts with cargo loaded.\n"
            + "- Van: transports cargo with smaller capacity.\n\n"
            + "Vehicle levels currently change the vehicle appearance:\n"
            + "- Truck Level 1 is red, Truck Level 2 is blue.\n"
            + "- Bus Level 1 is blue, Bus Level 2 is green.\n"
            + "- Van Level 1 is black, Van Level 2 is silver.\n\n"
            + "8. Economy\n"
            + "Your money changes when you build roads, bridges, stops, buy vehicles, and earn income from transport.\n"
            + "Click the money display to open the economy dashboard.\n"
            + "You can adjust the tax rate and see recent transactions.\n"
            + "Every day, maintenance costs are deducted.\n"
            + "If your balance becomes too low, the game ends in bankruptcy.\n\n"
            + "9. Saving and Loading\n"
            + "Open the pause menu to save the game.\n"
            + "Saved games can be loaded from the main menu using Load Game.\n"
            + "The game saves important progress such as money, routes, stops, vehicles, cargo, passengers, bridge types, and vehicle levels.\n\n"
            + "10. Pause and Speed\n"
            + "Use the pause and speed controls to stop or speed up the simulation.\n"
            + "The game supports normal, fast, and very fast speeds.\n"
            + "Press Escape to open the pause menu or cancel the current tool mode.\n\n"
            + "Tips:\n"
            + "- Build stops near cities and facilities before creating routes.\n"
            + "- Make sure your route has at least two stops.\n"
            + "- If a vehicle cannot be bought, check that the route is connected and the first stop is free.\n"
            + "- Watch your money. Building too much too early can lead to bankruptcy.";

    private final GameLauncher mainGame;
    private Stage stage;
    private Skin skin;
    private Texture backgroundTexture;

    public TutorialScreen(GameLauncher mainGame) {
        this.mainGame = mainGame;
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);
        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));

        Table root = new Table();
        root.setFillParent(true);
        stage.addActor(root);

        backgroundTexture = new Texture(Gdx.files.internal("ui/mainmenu3_bg.png"));
        root.setBackground(new TextureRegionDrawable(new TextureRegion(backgroundTexture)));

        Table window = new Table(skin);
        window.setBackground("default-window");
        window.pad(24);

        Label title = new Label("Tutorial", skin);
        title.setAlignment(Align.center);

        Label tutorialText = new Label(TUTORIAL_TEXT, skin);
        tutorialText.setWrap(true);
        tutorialText.setAlignment(Align.topLeft);

        Table textTable = new Table();
        textTable.top().left();
        textTable.add(tutorialText).width(790f).pad(16f).top().left().row();
        textTable.add(buildCreditsSection()).width(760f).padTop(10f).padBottom(24f).center();

        ScrollPane scrollPane = new ScrollPane(textTable, skin);
        scrollPane.setFadeScrollBars(false);
        scrollPane.setScrollingDisabled(true, false);

        TextButton backButton = new TextButton("Back", skin);
        backButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                ((Game) Gdx.app.getApplicationListener()).setScreen(new MainMenuScreen(mainGame));
            }
        });

        window.add(title).padBottom(14f).row();
        window.add(scrollPane).width(860f).height(470f).padBottom(18f).row();
        window.add(backButton).width(180f).height(45f);

        root.add(window).width(920f).height(620f);
    }

    private Table buildCreditsSection() {
        Table credits = new Table(skin);
        credits.setBackground("default-pane");
        credits.pad(22f);

        Label creditsTitle = new Label("CREDITS", skin);
        creditsTitle.setAlignment(Align.center);
        creditsTitle.setColor(new Color(0.95f, 0.78f, 0.38f, 1f));
        creditsTitle.setFontScale(1.35f);

        Label subtitle = new Label("SimiUtopia was created by", skin);
        subtitle.setAlignment(Align.center);
        subtitle.setColor(Color.LIGHT_GRAY);

        credits.add(creditsTitle).center().padBottom(10f).row();
        credits.add(subtitle).center().padBottom(18f).row();
        addCreditName(credits, "Al-Shameri Esam");
        addCreditName(credits, "Alkharoubi Mohannad");
        addCreditName(credits, "Ahmed Moosa");
        addCreditName(credits, "Michael Tawfik");

        return credits;
    }

    private void addCreditName(Table credits, String name) {
        Label nameLabel = new Label(name, skin);
        nameLabel.setAlignment(Align.center);
        nameLabel.setColor(Color.WHITE);
        nameLabel.setFontScale(1.08f);
        credits.add(nameLabel).center().padBottom(8f).row();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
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
        if (stage != null) stage.dispose();
        if (skin != null) skin.dispose();
        if (backgroundTexture != null) backgroundTexture.dispose();
    }
}
