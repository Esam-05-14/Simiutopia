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

import java.util.List;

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
    private TextButton assignRouteBtn; // Promoted to class level so the naming window can reach it!

    private Table pauseMenuWindow;

    // Shop Window Elements
    private Table vehicleShopWindow;
    private SelectBox<String> classSelect;
    private SelectBox<String> cargoSelect;
    private SelectBox<String> levelSelect;
    private SelectBox<String> routeSelect; // Added route dropdown

    // Route Naming Window Elements
    private Table routeNamingWindow;
    private TextField routeNameField;
    private Label routeErrorLabel;

    public GameHUD(GameLoop gameLoop, InputHandler inputHandler) {
        this.gameLoop = gameLoop;
        this.inputHandler = inputHandler;
        this.stage = new Stage();
        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));

        buildHUD();
        buildPauseMenu();
        buildVehicleShop();
        buildRouteNamingWindow();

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

        // --- FIXED ASSIGN ROUTE LOGIC ---
        assignRouteBtn = new TextButton("Assign Route", skin);
        assignRouteBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (assignRouteBtn.getText().toString().equals("Finish Route")) {
                    if (inputHandler != null) inputHandler.finishRouteMode();
                    assignRouteBtn.setText("Assign Route");
                } else {
                    routeNamingWindow.setVisible(true); // Open custom dialog!
                }
            }
        });
        bottomToolbar.add(assignRouteBtn).padRight(10).width(100).height(40);

        // --- FIXED BUY VEHICLE LOGIC ---
        TextButton buyVehicleBtn = new TextButton("Buy Vehicle", skin);
        buyVehicleBtn.addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y){
                // Fetch the latest routes right before opening the shop!
                if (inputHandler != null) {
                    List<String> routes = inputHandler.getAllRouteNames();
                    if (routes.isEmpty()) routes.add("No Routes Available");
                    routeSelect.setItems(routes.toArray(new String[0]));
                }
                vehicleShopWindow.setVisible(true);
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

        rootTable.add(bottomToolbar).fillX().bottom(); // Fill with the width of the screen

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
                // game.setScreen(new MainMenuScreen()); // UNCOMMENT THIS LATER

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

    private void buildVehicleShop() {
        vehicleShopWindow = new Table(skin);
        vehicleShopWindow.setBackground("default-window");
        vehicleShopWindow.setSize(300, 280);

        // Center the window on the screen
        vehicleShopWindow.setPosition(
            (Gdx.graphics.getWidth() - 300) / 2f,
            (Gdx.graphics.getHeight() - 280) / 2f
        );

        Label title = new Label("Vehicle Dealership", skin);

        // 1. Class Dropdown
        classSelect = new SelectBox<>(skin);
        classSelect.setItems("Truck", "Van", "Bus");

        // 2. Cargo Dropdown
        cargoSelect = new SelectBox<>(skin);
        cargoSelect.setItems("WOOD", "IRON", "STEEL", "TIN_PAPER", "PROCESSED_PAPER", "FURNITURE");

        // 3. Level Dropdown
        levelSelect = new SelectBox<>(skin);
        levelSelect.setItems("Level 1 (Red)", "Level 2 (Blue)");

        // 4. Route Dropdown
        routeSelect = new SelectBox<>(skin);

        // Listener to hide Cargo if Bus is selected!
        classSelect.addListener(new com.badlogic.gdx.scenes.scene2d.utils.ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                if (classSelect.getSelected().equals("Bus")) {
                    cargoSelect.setDisabled(true);
                } else {
                    cargoSelect.setDisabled(false);
                }
            }
        });

        TextButton confirmBtn = new TextButton("Confirm & Place", skin);
        TextButton cancelBtn = new TextButton("Cancel", skin);

        confirmBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // Send ALL 4 choices to the InputHandler!
                if (inputHandler != null) {
                    inputHandler.prepareVehicleSpawn(
                        classSelect.getSelected(),
                        cargoSelect.getSelected(),
                        levelSelect.getSelected(),
                        routeSelect.getSelected()
                    );
                }
                vehicleShopWindow.setVisible(false); // Hide window
            }
        });

        cancelBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                vehicleShopWindow.setVisible(false);
            }
        });

        // PERFECTED LAYOUT (Order: Title -> Class -> Cargo -> Level -> Route -> Buttons)
        vehicleShopWindow.add(title).colspan(2).padBottom(20).row();

        vehicleShopWindow.add(new Label("Type:", skin)).left().padRight(10);
        vehicleShopWindow.add(classSelect).width(150).padBottom(10).row();

        vehicleShopWindow.add(new Label("Cargo:", skin)).left().padRight(10);
        vehicleShopWindow.add(cargoSelect).width(150).padBottom(10).row();

        vehicleShopWindow.add(new Label("Level:", skin)).left().padRight(10);
        vehicleShopWindow.add(levelSelect).width(150).padBottom(10).row();

        vehicleShopWindow.add(new Label("Route:", skin)).left().padRight(10);
        vehicleShopWindow.add(routeSelect).width(150).padBottom(20).row();

        vehicleShopWindow.add(confirmBtn).padRight(10);
        vehicleShopWindow.add(cancelBtn);

        vehicleShopWindow.setVisible(false); // Hide initially
        stage.addActor(vehicleShopWindow);
    }

    private void buildRouteNamingWindow() {
        routeNamingWindow = new Table(skin);
        routeNamingWindow.setBackground("default-window");
        routeNamingWindow.setSize(300, 150);
        routeNamingWindow.setPosition((Gdx.graphics.getWidth() - 300) / 2f, (Gdx.graphics.getHeight() - 150) / 2f);

        Label title = new Label("Name Your Route:", skin);
        routeNameField = new TextField("", skin);
        routeErrorLabel = new Label("", skin);
        routeErrorLabel.setColor(Color.RED); // Red error text below the box!

        TextButton okBtn = new TextButton("Start Route", skin);
        TextButton cancelBtn = new TextButton("Cancel", skin);

        okBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (inputHandler != null) {
                    String error = inputHandler.tryStartRoute(routeNameField.getText());
                    if (error != null) {
                        routeErrorLabel.setText(error); // Show the duplicate error!
                    } else {
                        routeNamingWindow.setVisible(false);
                        routeNameField.setText("");
                        routeErrorLabel.setText("");
                        assignRouteBtn.setText("Finish Route"); // Update the correct button text!
                    }
                }
            }
        });

        cancelBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                routeNamingWindow.setVisible(false);
                routeErrorLabel.setText("");
            }
        });

        routeNamingWindow.add(title).colspan(2).padBottom(10).row();
        routeNamingWindow.add(routeNameField).colspan(2).width(200).padBottom(5).row();
        routeNamingWindow.add(routeErrorLabel).colspan(2).padBottom(10).row();
        routeNamingWindow.add(okBtn).padRight(10);
        routeNamingWindow.add(cancelBtn);

        routeNamingWindow.setVisible(false);
        stage.addActor(routeNamingWindow);
    }

    public void togglePauseMenu(){
        pauseMenuWindow.setVisible(!pauseMenuWindow.isVisible());
    }

    public void updateDateLabel(String currentFormattedDate) {
        if (dateLabel != null) {
            dateLabel.setText(currentFormattedDate);
        }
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
        // Formats the long into a nice comma-separated string: "$ 450,000"
        if (moneyLabel != null) {
            moneyLabel.setText(String.format("$ %,d", currentBalance));

            // Optional: Turn the text red if they are in debt!
            if (currentBalance < 0) {
                moneyLabel.setColor(com.badlogic.gdx.graphics.Color.RED);
            } else {
                moneyLabel.setColor(com.badlogic.gdx.graphics.Color.GREEN);
            }
        }
    }

    public void showBankruptcy() {
        // TODO: Pop up a "Game Over" dialog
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
