package elte.games.view;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import elte.games.model.core.GameLoop;
import elte.games.model.core.GameTime;
import elte.games.model.core.enums.BridgeType;
import elte.games.model.core.enums.GameSpeed;

public class GameHUD {
    private Stage stage;
    private Skin skin;

    private GameLoop gameLoop;
    private InputHandler inputHandler;


    // UI Elements we need to update later
    private Label moneyLabel;
    private Label dateLabel;
    private Label detailsLabel;
    private TextButton assignStopBtn;
    private Table pauseMenuWindow;
    private boolean gameOverDisplayed = false;

    public GameHUD(GameLoop gameLoop, InputHandler inputHandler) {
        this.gameLoop = gameLoop;
        this.inputHandler = inputHandler;
        this.stage = new Stage();
        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));

        buildHUD();
        buildPauseMenu();

        // TODO: Initialize fonts, money labels, and build menus
    }

    public void setInputHandler(InputHandler inputHandler) {
        this.inputHandler = inputHandler;
    }

    private void buildHUD() {
        // 1. The Root Table fills the whole screen
        Table rootTable = new Table();
        rootTable.setFillParent(true);

        // 2. Top Right: Details Box
        Table detailsBox = new Table(skin);
        detailsBox.setBackground("default-pane"); // Gives it a gray background
        detailsLabel = new Label("Details:\nVehicles: 0\nMaintenance: $0\nProfit: $0", skin);
        detailsBox.add(detailsLabel).pad(10).left();

        // 3. Bottom Toolbar
        Table bottomToolbar = new Table(skin);
        bottomToolbar.setBackground("default-pane");

        // 3a. Time Controls (Bottom Left)
        dateLabel = new Label("2020 05 30", skin);
        bottomToolbar.add(dateLabel).padRight(15);
        TextButton pauseBtn = new TextButton("||", skin);
        TextButton speed1xBtn = new TextButton("1x", skin);
        TextButton speed2xBtn = new TextButton("2x", skin);
        TextButton speed4xBtn = new TextButton("4x", skin);

        pauseBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                gameLoop.togglePause();
            }
        });

        speed1xBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (!gameLoop.isRunning()) gameLoop.togglePause(); // Unpause if it was paused
                gameLoop.setSpeed(GameSpeed.NORMAL);
            }
        });

        speed2xBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (!gameLoop.isRunning()) gameLoop.togglePause();
                gameLoop.setSpeed(GameSpeed.FAST);
            }
        });

        speed4xBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (!gameLoop.isRunning()) gameLoop.togglePause();
                gameLoop.setSpeed(GameSpeed.VERY_FAST);
            }
        });

        // Add them to the toolbar
        bottomToolbar.add(pauseBtn).padRight(5);
        bottomToolbar.add(speed1xBtn).padRight(5);
        bottomToolbar.add(speed2xBtn).padRight(5);
        bottomToolbar.add(speed4xBtn).padRight(20);

        // 3b. Action Buttons (Bottom Center)
        SelectBox<BridgeType> bridgeTypeSelect = new SelectBox<>(skin);
        bridgeTypeSelect.setItems(BridgeType.WOODEN, BridgeType.CONCRETE, BridgeType.SUSPENSION);

        TextButton buildBridgeBtn = new TextButton("Build Bridge", skin);

        buildBridgeBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                BridgeType selectedType = bridgeTypeSelect.getSelected();
                System.out.println("Bridge Mode Activated! Type: " + selectedType.name());

                if (inputHandler != null) {
                    inputHandler.setMode(InputHandler.InputMode.BUILD_BRIDGE, bridgeTypeSelect.getSelected());
                }
            }
        });
        bottomToolbar.add(bridgeTypeSelect).padRight(5).width(110).height(40);
        bottomToolbar.add(buildBridgeBtn).padRight(10).width(100).height(40);

        TextButton buildRoadBtn = new TextButton("Build Road", skin);
        buildRoadBtn.addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y){
                // Trigger the AAA Shadow Preview logic!
                if (inputHandler != null) {
                    inputHandler.toggleBuildMode();
                }
            }
        });
        bottomToolbar.add(buildRoadBtn).padRight(10).width(100).height(40);

        assignStopBtn = new TextButton("Assign Stop", skin);
        assignStopBtn.addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y){
                if (inputHandler != null) {
                    boolean enabled = inputHandler.toggleStopPlacementMode();
                    assignStopBtn.setText(enabled ? "Stop ON" : "Assign Stop");
                }
            }
        });
        bottomToolbar.add(assignStopBtn).padRight(10).width(100).height(40);

        TextButton assignRouteBtn = new TextButton("Assign Route", skin);

        assignRouteBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {

                inputHandler.toggleAssignRouteMode();
            }
        });

        bottomToolbar.add(assignRouteBtn).padRight(10).width(100).height(40);

        TextButton buyVehicleBtn = new TextButton("Buy Vehicle", skin);
        buyVehicleBtn.addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y){
                if (inputHandler != null) {
                    inputHandler.setMode(InputHandler.InputMode.SPAWN_VEHICLE, null);
                }
            }
        });
        bottomToolbar.add(buyVehicleBtn).padRight(10).width(100).height(40);

        // 3c. Money (Bottom Right)
        moneyLabel = new Label("$ 500,000", skin);
        moneyLabel.setColor(Color.GREEN);
        // expandX() pushes the money label all the way to the right
        bottomToolbar.add(moneyLabel).expandX().right().padRight(10);

        // 4. Assemble the Root Table
        rootTable.top().right(); // Start placing things at the top right
        rootTable.add(detailsBox).width(200).pad(10).row();

        rootTable.add().expandY().row(); // Add empty space to push the toolbar to the bottom

        rootTable.add(bottomToolbar).fillX().bottom(); // Fill the width of the screen

        stage.addActor(rootTable);
    }

    private void buildPauseMenu() {
        // We use a Window instead of a Table so it has a nice border and background
        pauseMenuWindow = new Table(skin);
        pauseMenuWindow.setBackground("default-window");
        pauseMenuWindow.setFillParent(true); // Fills screen to center the buttons

        Table buttonContainer = new Table();

        TextButton resumeBtn = new TextButton("Resume", skin);
        TextButton saveBtn = new TextButton("Save Game", skin);
        TextButton exitMainBtn = new TextButton("Exit to Main Menu", skin);
        TextButton exitDesktopBtn = new TextButton("Exit to Desktop", skin);

        // Add buttons in a vertical column
        buttonContainer.add(resumeBtn).width(200).height(50).padBottom(10).row();
        buttonContainer.add(saveBtn).width(200).height(50).padBottom(10).row();
        buttonContainer.add(exitMainBtn).width(200).height(50).padBottom(10).row();
        buttonContainer.add(exitDesktopBtn).width(200).height(50);

        // Click listener to hide the menu when "Resume" is clicked
        resumeBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                togglePauseMenu();
            }
        });

        // Click listener to actually exit the game
        exitDesktopBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        exitMainBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // 1. Grab the main Game instance
                Game game = (Game) Gdx.app.getApplicationListener();

                // 2. Save a reference to the current GameScreen so we can destroy it
                Screen currentScreen = game.getScreen();

                // 3. Switch back to your friend's Main Menu
                 game.setScreen(new MainMenuScreen()); // UNCOMMENT THIS LATER

                // 4. CRITICAL: Dispose of the heavy game world and HUD!
                if (currentScreen != null) {
                    currentScreen.dispose();
                }
            }
        });

        pauseMenuWindow.add(buttonContainer);
        pauseMenuWindow.setVisible(false); // Hide it until the player presses Escape!

        stage.addActor(pauseMenuWindow);
    }

    public void togglePauseMenu(){
        pauseMenuWindow.setVisible(!pauseMenuWindow.isVisible());
    }

    public void updateDateLabel(String currentFormattedDate) {
        if (dateLabel != null) {
            dateLabel.setText(currentFormattedDate);
        }
    }
    public void updateDetails(long currentBalance, long startingBalance, int vehicles,long dailyMaintenance){
        detailsLabel.setText("Details:\nVehicles: "+vehicles+"\nDaily Maintenance: $"+dailyMaintenance+"\nProfit: $"+(currentBalance-startingBalance));

    }

    public void syncStopModeIndicator(boolean isEnabled) {
        if (assignStopBtn != null) {
            assignStopBtn.setText(isEnabled ? "Stop ON" : "Assign Stop");
        }
    }

    public void render() {
        stage.act(Gdx.graphics.getDeltaTime());
        stage.draw();
    }

    public void updateMoneyLabel(long currentBalance) {
        // TODO: Update the text labels on the screen
        if (moneyLabel != null) {
            // Formats the long into a nice comma-separated string: "$ 450,000"
            moneyLabel.setText(String.format("$ %,d", currentBalance));

            // Optional: Turn the text red if they are in debt!
            if (currentBalance < 0) {
                moneyLabel.setColor(com.badlogic.gdx.graphics.Color.RED);
            } else {
                moneyLabel.setColor(com.badlogic.gdx.graphics.Color.GREEN);
            }
        }
    }

    public void showGameOverOverlay() {
        gameOverDisplayed = true;

        // 1. Create a dark, semi-transparent background table
        Table overlay = new Table();
        overlay.setFillParent(true);
        // Optional: If you have a white pixel texture, you can tint it black for a dimming effect
        // overlay.setBackground(new TextureRegionDrawable(whitePixel).tint(new Color(0, 0, 0, 0.7f)));

        // 2. Create the Game Over Window/Box
        Table dialogBox = new Table();
         dialogBox.setBackground(skin.getDrawable("default-window")); // Use your UI skin here

        // 3. Add the Text

        Label titleLabel = new Label("GAME OVER", skin);
         titleLabel.setFontScale(2.0f); // Make it huge!

        Label reasonLabel = new Label("You declared bankruptcy.", skin);

        // --- NEW: MAIN MENU BUTTON ---
        TextButton exitMainBtn = new TextButton("Main Menu", skin);

        exitMainBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // 1. Grab the main Game instance
                Game game = (Game) Gdx.app.getApplicationListener();

                // 2. Save a reference to the current GameScreen so we can destroy it
                Screen currentScreen = game.getScreen();

                // 3. Switch back to your friend's Main Menu
                 game.setScreen(new MainMenuScreen()); // UNCOMMENT THIS LATER

                // 4. CRITICAL: Dispose of the heavy game world and HUD!
                if (currentScreen != null) {
                    currentScreen.dispose();
                }
            }
        });

        // --- NEW: EXIT GAME BUTTON ---
        TextButton exitButton = new TextButton("Exit Game", skin);
        exitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("Shutting down game...");
                // This safely closes the LibGDX application!
                Gdx.app.exit();
            }
        });

        // 4. Pack it all into the dialog box (Stacked vertically)
        dialogBox.add(titleLabel).pad(20).row();
        dialogBox.add(reasonLabel).padBottom(30).row();

        // Add the Main Menu button, push it to the next row
        dialogBox.add(exitMainBtn).width(200).height(50).padBottom(10).row();

        // Add the Exit button below it
        dialogBox.add(exitButton).width(200).height(50).padBottom(20);

        // 5. Add to stage
        overlay.add(dialogBox);
        stage.addActor(overlay);
    }
    public boolean isGameOverDisplayed() {
        return gameOverDisplayed;
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public void dispose() {
        stage.dispose();
        skin.dispose();
    }

    public InputProcessor getStage() {
        return stage;
    }
}
