package elte.games.view;

import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import elte.games.GameLauncher;
import elte.games.commands.ActionResult;
import elte.games.model.core.Economy.EconomyManager;
import elte.games.model.core.GameLoop;
import elte.games.enums.BridgeType;
import elte.games.enums.GameSpeed;
import elte.games.persistance.SaveManager;
import elte.games.model.core.GameTime;
import elte.games.model.core.Transport.Stop;
import elte.games.util.DebugLog;


import java.util.ArrayList;
import java.util.List;

public class GameHUD {
    private static final String DUPLICATE_STOP_MESSAGE = "This stop is already in the route.";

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
    private Table routeDialog;
    private Table routeNamingDialog;
    private Table dealershipDialog;
    private boolean gameOverDisplayed = false;

    public GameHUD(GameLoop gameLoop, InputHandler inputHandler) {
        this.gameLoop = gameLoop;
        this.inputHandler = inputHandler;
        this.stage = new Stage();
        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));

        // --- NEW: Global Keyboard Listener for the UI ---
        stage.addListener(new InputListener() {
            @Override
            public boolean keyDown(InputEvent event, int keycode) {
                if (keycode == Input.Keys.ESCAPE) {

                    // RULE 3: If the menu is already open, just close it.
                    if (pauseMenuWindow.isVisible()) {
                        togglePauseMenu();
                        return true; // Input handled!
                    }

                    // RULE 1: If holding a tool, cancel it and go back to CAMERA_DRAG
                    if (GameHUD.this.inputHandler.getCurrentMode() != InputHandler.InputMode.CAMERA_DRAG) {
                        GameHUD.this.inputHandler.setMode(InputHandler.InputMode.CAMERA_DRAG, (BridgeType) null);

                        // Reset the text on the Stop button just in case they were using it
                        syncStopModeIndicator(false);

                        DebugLog.debug("Tool canceled via Escape key.");
                        return true; // Input handled!
                    }

                    // RULE 2: No tools active, menu is closed. Open the Pause Menu!
                    togglePauseMenu();
                    return true; // Input handled!
                }
                return false; // Not the escape key, let other systems handle it
            }
        });

        buildHUD();
        buildPauseMenu();
    }

    public void setInputHandler(InputHandler inputHandler) {
        this.inputHandler = inputHandler;
    }

//    private void buildHUD() {
//        // 1. The Root Table fills the whole screen
//        Table rootTable = new Table();
//        rootTable.setFillParent(true);
//
//        // 2. Top Right: Details Box
//        Table detailsBox = new Table(skin);
//        detailsBox.setBackground("default-pane"); // Gives it a gray background
//        detailsLabel = new Label("Details:\nVehicles: 0\nMaintenance: $0\nProfit: $0", skin);
//        detailsBox.add(detailsLabel).pad(10).left();
//
//        // 3. Bottom Toolbar
//        Table bottomToolbar = new Table(skin);
//        bottomToolbar.setBackground("default-pane");
//
//        // 3a. Time Controls (Bottom Left)
//        dateLabel = new Label("2020 05 30", skin);
//        bottomToolbar.add(dateLabel).padRight(15);
//        TextButton pauseBtn = new TextButton("||", skin);
//        TextButton speed1xBtn = new TextButton("1x", skin);
//        TextButton speed2xBtn = new TextButton("2x", skin);
//        TextButton speed4xBtn = new TextButton("4x", skin);
//
//        pauseBtn.addListener(new ClickListener() {
//            @Override
//            public void clicked(InputEvent event, float x, float y) {
//                gameLoop.togglePause();
//            }
//        });
//
//        speed1xBtn.addListener(new ClickListener() {
//            @Override
//            public void clicked(InputEvent event, float x, float y) {
//                if (!gameLoop.isRunning()) gameLoop.togglePause(); // Unpause if it was paused
//                gameLoop.setSpeed(GameSpeed.NORMAL);
//            }
//        });
//
//        speed2xBtn.addListener(new ClickListener() {
//            @Override
//            public void clicked(InputEvent event, float x, float y) {
//                if (!gameLoop.isRunning()) gameLoop.togglePause();
//                gameLoop.setSpeed(GameSpeed.FAST);
//            }
//        });
//
//        speed4xBtn.addListener(new ClickListener() {
//            @Override
//            public void clicked(InputEvent event, float x, float y) {
//                if (!gameLoop.isRunning()) gameLoop.togglePause();
//                gameLoop.setSpeed(GameSpeed.VERY_FAST);
//            }
//        });
//
//        // Add them to the toolbar
//        bottomToolbar.add(pauseBtn).padRight(5);
//        bottomToolbar.add(speed1xBtn).padRight(5);
//        bottomToolbar.add(speed2xBtn).padRight(5);
//        bottomToolbar.add(speed4xBtn).padRight(20);
//
//        // 3b. Action Buttons (Bottom Center)
//        SelectBox<BridgeType> bridgeTypeSelect = new SelectBox<>(skin);
//        bridgeTypeSelect.setItems(BridgeType.WOODEN, BridgeType.CONCRETE, BridgeType.METAL);
//        bridgeTypeSelect.addListener(new com.badlogic.gdx.scenes.scene2d.utils.ChangeListener() {
//            @Override
//            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
//                if (inputHandler != null) {
//                    inputHandler.updateSelectedBridgeType(bridgeTypeSelect.getSelected());
//                }
//            }
//        });
//
//        TextButton buildBridgeBtn = new TextButton("Build Bridge", skin);
//
//        buildBridgeBtn.addListener(new ClickListener() {
//            @Override
//            public void clicked(InputEvent event, float x, float y) {
//                BridgeType selectedType = bridgeTypeSelect.getSelected();
//                DebugLog.debug("Bridge Mode Activated! Type: " + selectedType.name());
//
//                if (inputHandler != null) {
//                    inputHandler.setMode(InputHandler.InputMode.BUILD_BRIDGE, bridgeTypeSelect.getSelected());
//                }
//            }
//        });
//        bottomToolbar.add(bridgeTypeSelect).padRight(5).width(110).height(40);
//        bottomToolbar.add(buildBridgeBtn).padRight(10).width(100).height(40);
//
//        TextButton buildRoadBtn = new TextButton("Build Road", skin);
//        buildRoadBtn.addListener(new ClickListener(){
//            @Override
//            public void clicked(InputEvent event, float x, float y){
//                // Trigger the AAA Shadow Preview logic!
//                if (inputHandler != null) {
//                    inputHandler.toggleBuildMode();
//                }
//            }
//        });
//        bottomToolbar.add(buildRoadBtn).padRight(10).width(100).height(40);
//
//        assignStopBtn = new TextButton("Assign Stop", skin);
//        assignStopBtn.addListener(new ClickListener(){
//            @Override
//            public void clicked(InputEvent event, float x, float y){
//                if (inputHandler != null) {
//                    boolean enabled = inputHandler.toggleStopPlacementMode();
//                    assignStopBtn.setText(enabled ? "Stop ON" : "Assign Stop");
//                }
//            }
//        });
//        bottomToolbar.add(assignStopBtn).padRight(10).width(100).height(40);
//
//        TextButton assignRouteBtn = new TextButton("Assign Route", skin);
//
//        assignRouteBtn.addListener(new ClickListener() {
//            @Override
//            public void clicked(InputEvent event, float x, float y) {
//                showRouteNamingDialog();
//            }
//        });
//
//        bottomToolbar.add(assignRouteBtn).padRight(10).width(100).height(40);
//
//        TextButton buyVehicleBtn = new TextButton("Buy Vehicle", skin);
//        buyVehicleBtn.addListener(new ClickListener(){
//            @Override
//            public void clicked(InputEvent event, float x, float y){
//                if (inputHandler != null) {
//                    inputHandler.setMode(InputHandler.InputMode.CAMERA_DRAG, null);
//                }
//                // 2. Open the window
//                showDealershipDialog();
//            }
//        });
//        bottomToolbar.add(buyVehicleBtn).padRight(10).width(100).height(40);
//
//        // 3c. Money (Bottom Right)
//        moneyLabel = new Label("$ 500,000", skin);
//        moneyLabel.setColor(Color.GREEN);
//        // expandX() pushes the money label all the way to the right
//        bottomToolbar.add(moneyLabel).expandX().right().padRight(10);
//
//        // 4. Assemble the Root Table
//        rootTable.top().right(); // Start placing things at the top right
//        rootTable.add(detailsBox).width(200).pad(10).row();
//
//        rootTable.add().expandY().row(); // Add empty space to push the toolbar to the bottom
//
//        rootTable.add(bottomToolbar).fillX().bottom(); // Fill the width of the screen
//
//        stage.addActor(rootTable);
//    }
private void buildHUD() {
    // 1. The Root Table fills the whole screen
    Table rootTable = new Table();
    rootTable.setFillParent(true);

    // --- UPGRADE 1: SLEEK DETAILS BOX ---
    Table detailsBox = new Table();

    // Create a modern, semi-transparent dark background (like your economy menu)
    com.badlogic.gdx.graphics.Pixmap pixmap = new com.badlogic.gdx.graphics.Pixmap(1, 1, com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
    pixmap.setColor(new com.badlogic.gdx.graphics.Color(0.1f, 0.1f, 0.1f, 0.85f)); // Dark gray, 85% opacity
    pixmap.fill();
    detailsBox.setBackground(new com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable(new com.badlogic.gdx.graphics.Texture(pixmap)));
    pixmap.dispose();

    detailsLabel = new Label("Details:\nVehicles: 0\nDaily Maintenance: $0\nProfit: $0", skin);

    // --- UPGRADE 2: STOP THE SHAKING ---
    // 1. Force the text to align to the top-left of its container
    detailsLabel.setAlignment(com.badlogic.gdx.utils.Align.topLeft);
    // 2. Lock the width of the cell to 250 pixels so it NEVER resizes dynamically!
    detailsBox.add(detailsLabel).width(250).minHeight(100).pad(15);


    // --- BOTTOM TOOLBAR (No changes to your buttons) ---
    Table bottomToolbar = new Table(skin);
    bottomToolbar.setBackground("default-pane");

    // Time Controls
    dateLabel = new Label("Day 1 08:00", skin);
    dateLabel.setAlignment(com.badlogic.gdx.utils.Align.left); // Keep text aligned left
    bottomToolbar.add(dateLabel).width(120).padLeft(10).padRight(15);
    TextButton pauseBtn = new TextButton("||", skin);
    TextButton speed1xBtn = new TextButton("1x", skin);
    TextButton speed2xBtn = new TextButton("2x", skin);
    TextButton speed4xBtn = new TextButton("4x", skin);

    pauseBtn.addListener(new ClickListener() {
        @Override
        public void clicked(InputEvent event, float x, float y) { gameLoop.togglePause(); }
    });
    speed1xBtn.addListener(new ClickListener() {
        @Override
        public void clicked(InputEvent event, float x, float y) {
            if (!gameLoop.isRunning()) gameLoop.togglePause();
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

    bottomToolbar.add(pauseBtn).padRight(5);
    bottomToolbar.add(speed1xBtn).padRight(5);
    bottomToolbar.add(speed2xBtn).padRight(5);
    bottomToolbar.add(speed4xBtn).padRight(20);

    // Action Buttons
    SelectBox<BridgeType> bridgeTypeSelect = new SelectBox<>(skin);
    bridgeTypeSelect.setItems(BridgeType.WOODEN, BridgeType.CONCRETE, BridgeType.METAL);
    bridgeTypeSelect.addListener(new com.badlogic.gdx.scenes.scene2d.utils.ChangeListener() {
        @Override
        public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
            if (inputHandler != null) inputHandler.updateSelectedBridgeType(bridgeTypeSelect.getSelected());
        }
    });

    TextButton buildBridgeBtn = new TextButton("Build Bridge", skin);
    buildBridgeBtn.addListener(new ClickListener() {
        @Override
        public void clicked(InputEvent event, float x, float y) {
            if (inputHandler != null) inputHandler.setMode(InputHandler.InputMode.BUILD_BRIDGE, bridgeTypeSelect.getSelected());
        }
    });
    bottomToolbar.add(bridgeTypeSelect).padRight(5).width(110).height(40);
    bottomToolbar.add(buildBridgeBtn).padRight(10).width(100).height(40);

    TextButton buildRoadBtn = new TextButton("Build Road", skin);
    buildRoadBtn.addListener(new ClickListener(){
        @Override
        public void clicked(InputEvent event, float x, float y){
            if (inputHandler != null) inputHandler.toggleBuildMode();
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
        public void clicked(InputEvent event, float x, float y) { showRouteNamingDialog(); }
    });
    bottomToolbar.add(assignRouteBtn).padRight(10).width(100).height(40);

    TextButton buyVehicleBtn = new TextButton("Buy Vehicle", skin);
    buyVehicleBtn.addListener(new ClickListener(){
        @Override
        public void clicked(InputEvent event, float x, float y){
            if (inputHandler != null) inputHandler.setMode(InputHandler.InputMode.CAMERA_DRAG, null);
            showDealershipDialog();
        }
    });
    bottomToolbar.add(buyVehicleBtn).padRight(10).width(100).height(40);

    // Money
    moneyLabel = new Label("$ 500,000", skin);
    moneyLabel.setColor(Color.GREEN);
    moneyLabel.setAlignment(com.badlogic.gdx.utils.Align.right);
    bottomToolbar.add(moneyLabel).expandX().right().width(150).padRight(10);


    // --- UPGRADE 3: ASSEMBLE THE ROOT TABLE ---

    // This pushes the details box to the absolute Top-Left of the screen, with a 20px margin!
    // If you want it on the Right instead, just change `.left()` to `.right()`!
    rootTable.add(detailsBox).expand().top().left().pad(20).row();

    // This pushes the toolbar to the absolute Bottom of the screen
    rootTable.add(bottomToolbar).fillX().bottom();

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
        saveBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                SaveManager saveManager = new SaveManager();
                saveManager.saveGame(inputHandler.getModel(), inputHandler.getModel().getGameName());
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
                GameLauncher game =(GameLauncher) Gdx.app.getApplicationListener();

                // 2. Save a reference to the current GameScreen so we can destroy it
                Screen currentScreen = game.getScreen();

                // 3. Switch back to your friend's Main Menu
                game.setScreen(new MainMenuScreen(game)); // UNCOMMENT THIS LATER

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

    private void showRouteNamingDialog() {
        // Remove any prior naming dialog
        if (routeNamingDialog != null) {
            routeNamingDialog.remove();
            routeNamingDialog = null;
        }

        routeNamingDialog = new Table();
        routeNamingDialog.setFillParent(true);
        routeNamingDialog.setTouchable(com.badlogic.gdx.scenes.scene2d.Touchable.enabled);
        routeNamingDialog.addListener(new ClickListener() {});

        Table popup = new Table(skin);
        popup.setBackground("default-window");
        popup.pad(20);

        Label title = new Label("Name Your Route", skin);
        title.setColor(Color.WHITE);
        popup.add(title).padBottom(10).row();

        TextField nameField = new TextField("", skin);
        popup.add(nameField).width(220).padBottom(5).row();

        Label errorLabel = new Label("", skin);
        errorLabel.setColor(Color.RED);
        popup.add(errorLabel).padBottom(10).row();

        Table buttons = new Table();
        TextButton okBtn = new TextButton("Next", skin);
        TextButton cancelBtn = new TextButton("Cancel", skin);

        okBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                String error = inputHandler.validateRouteName(nameField.getText());
                if (error != null) {
                    errorLabel.setText(error);
                    return;
                }
                String validName = nameField.getText().trim();
                routeNamingDialog.remove();
                routeNamingDialog = null;
                showRouteAssignmentDialog(validName);
            }
        });

        cancelBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                routeNamingDialog.remove();
                routeNamingDialog = null;
            }
        });

        buttons.add(okBtn).width(100).height(40).padRight(10);
        buttons.add(cancelBtn).width(100).height(40);
        popup.add(buttons);

        routeNamingDialog.add(popup);
        stage.addActor(routeNamingDialog);
        stage.setKeyboardFocus(nameField);
    }

    private void showRouteAssignmentDialog() {
        showRouteAssignmentDialog("Route " + System.currentTimeMillis() % 1000);
    }

    private void showRouteAssignmentDialog(String routeName) {
        // Remove any existing dialog first
        hideRouteAssignmentDialog();

        List<Stop> availableStops = inputHandler.getAvailableStops();

        // Full-screen transparent blocker to capture clicks outside the popup
        routeDialog = new Table();
        routeDialog.setFillParent(true);
        routeDialog.setTouchable(com.badlogic.gdx.scenes.scene2d.Touchable.enabled);
        routeDialog.addListener(new ClickListener() {
            // Intentionally empty — absorbs clicks behind the popup
        });

        // Centered fixed-size popup window
        Table popup = new Table(skin);
        popup.setBackground("default-window");
        popup.pad(20);

        Table content = new Table();
        Label titleLabel = new Label("Assign Route", skin);
        titleLabel.setColor(Color.WHITE);
        content.add(titleLabel).padBottom(15).row();

        if (availableStops == null || availableStops.isEmpty()) {
            Label emptyLabel = new Label("No stops placed yet.\nPlace stops on the map first.", skin);
            content.add(emptyLabel).padBottom(15).row();

            TextButton closeBtn = new TextButton("Close", skin);
            closeBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    hideRouteAssignmentDialog();
                }
            });
            content.add(closeBtn).width(150).height(40);
        } else {
            Label instructionLabel = new Label("Click stops to add them to the route in order:", skin);
            content.add(instructionLabel).padBottom(10).row();

            // Two-panel layout: available stops (left) and selected route (right)
            Table panels = new Table();

            // Left panel: available stops
            Table leftPanel = new Table();
            Label availableLabel = new Label("Available Stops", skin);
            leftPanel.add(availableLabel).padBottom(5).row();

            Table availableList = new Table();
            ScrollPane availableScroll = new ScrollPane(availableList, skin);
            availableScroll.setFadeScrollBars(false);
            leftPanel.add(availableScroll).width(200).height(250);

            // Right panel: selected route order
            Table rightPanel = new Table();
            Label selectedLabel = new Label("Route Order", skin);
            rightPanel.add(selectedLabel).padBottom(5).row();

            Table selectedList = new Table();
            ScrollPane selectedScroll = new ScrollPane(selectedList, skin);
            selectedScroll.setFadeScrollBars(false);
            rightPanel.add(selectedScroll).width(200).height(250);

            panels.add(leftPanel).padRight(15);
            panels.add(rightPanel);
            content.add(panels).padBottom(15).row();

            // Feedback label for validation messages
            Label feedbackLabel = new Label("", skin);
            feedbackLabel.setColor(Color.RED);
            content.add(feedbackLabel).padBottom(10).row();

            // Shared mutable state for the dialog
            List<Stop> selectedStops = new ArrayList<>();

            // Initial population
            refreshLists(availableStops, selectedStops, availableList, selectedList, feedbackLabel);

            // Buttons
            Table buttonRow = new Table();
            TextButton confirmBtn = new TextButton("Confirm", skin);
            TextButton cancelBtn = new TextButton("Cancel", skin);

            confirmBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if (selectedStops.size() < 2) {
                        feedbackLabel.setText("Add at least 2 stops to the route!");
                        return;
                    }
                    ActionResult result = inputHandler.createRouteFromStops(routeName, selectedStops);
                    if (result.success()) {
                        hideRouteAssignmentDialog();
                    } else {
                        feedbackLabel.setText(result.message());
                    }
                }
            });

            cancelBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    hideRouteAssignmentDialog();
                }
            });

            buttonRow.add(confirmBtn).width(150).height(40).padRight(10);
            buttonRow.add(cancelBtn).width(150).height(40);
            content.add(buttonRow);
        }

        popup.add(content);
        routeDialog.add(popup);
        stage.addActor(routeDialog);
    }

    private void hideRouteAssignmentDialog() {
        if (routeDialog != null) {
            routeDialog.remove();
            routeDialog = null;
        }
    }

    private void showDealershipDialog() {
        if (dealershipDialog != null) {
            dealershipDialog.remove();
            dealershipDialog = null;
        }

        dealershipDialog = new Table();
        dealershipDialog.setFillParent(true);
        dealershipDialog.setTouchable(com.badlogic.gdx.scenes.scene2d.Touchable.enabled);
        dealershipDialog.addListener(new ClickListener() {});

        Table popup = new Table(skin);
        popup.setBackground("default-window");
        popup.pad(20);

        Label title = new Label("Vehicle Dealership", skin);
        title.setColor(Color.WHITE);
        popup.add(title).colspan(2).padBottom(15).row();

        // Type dropdown
        SelectBox<String> classSelect = new SelectBox<>(skin);
        classSelect.setItems("Truck", "Van", "Bus");
        popup.add(new Label("Type:", skin)).left().padRight(10);
        popup.add(classSelect).width(160).padBottom(8).row();

        // Cargo dropdown
        SelectBox<String> cargoSelect = new SelectBox<>(skin);
        cargoSelect.setItems("WOOD", "IRON", "STEEL", "TIN_PAPER", "PROCESSED_PAPER", "FURNITURE");
        popup.add(new Label("Cargo:", skin)).left().padRight(10);
        popup.add(cargoSelect).width(160).padBottom(8).row();

        // Level dropdown
        SelectBox<String> levelSelect = new SelectBox<>(skin);
        levelSelect.setItems("Level 1", "Level 2");
        popup.add(new Label("Level:", skin)).left().padRight(10);
        popup.add(levelSelect).width(160).padBottom(8).row();

        // Route dropdown
        SelectBox<String> routeSelect = new SelectBox<>(skin);
        java.util.List<String> routeNames = inputHandler.getAllRouteNames();
        if (routeNames.isEmpty()) {
            routeSelect.setItems("(No routes saved)");
            routeSelect.setDisabled(true);
        } else {
            routeSelect.setItems(routeNames.toArray(new String[0]));
        }
        popup.add(new Label("Route:", skin)).left().padRight(10);
        popup.add(routeSelect).width(160).padBottom(15).row();

        // Disable cargo when Bus is selected
        classSelect.addListener(new com.badlogic.gdx.scenes.scene2d.utils.ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                cargoSelect.setDisabled("Bus".equals(classSelect.getSelected()));
            }
        });

        // Feedback label
        Label feedbackLabel = new Label("", skin);
        feedbackLabel.setColor(Color.RED);
        popup.add(feedbackLabel).colspan(2).padBottom(8).row();

        // Buttons
        Table buttons = new Table();
        TextButton confirmBtn = new TextButton("Confirm", skin);
        TextButton cancelBtn = new TextButton("Cancel", skin);

        confirmBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (routeSelect.isDisabled()) {
                    feedbackLabel.setText("Create a route first!");
                    return;
                }
                ActionResult result = inputHandler.spawnVehicleOnRoute(
                    classSelect.getSelected(),
                    cargoSelect.getSelected(),
                    levelSelect.getSelected(),
                    routeSelect.getSelected()
                );
                if (result.success()) {
                    dealershipDialog.remove();
                    dealershipDialog = null;
                } else {
                    feedbackLabel.setText(result.message());
                }
            }
        });

        cancelBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                dealershipDialog.remove();
                dealershipDialog = null;
            }
        });

        buttons.add(confirmBtn).width(140).height(40).padRight(10);
        buttons.add(cancelBtn).width(100).height(40);
        popup.add(buttons).colspan(2);

        dealershipDialog.add(popup);
        stage.addActor(dealershipDialog);
    }

    private void refreshLists(List<Stop> availableStops, List<Stop> selectedStops,
                              Table availableList, Table selectedList, Label feedbackLabel) {
        // Rebuild available list
        availableList.clear();
        for (Stop stop : availableStops) {
            String label = stop.getDisplayName();
            if (stop.getNearbyTargetName() != null && !stop.getNearbyTargetName().isEmpty()) {
                label += " (" + stop.getNearbyTargetName() + ")";
            }
            TextButton addBtn = new TextButton("+ " + label, skin);
            addBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if (selectedStopsContain(selectedStops, stop)) {
                        feedbackLabel.setText(DUPLICATE_STOP_MESSAGE);
                        return;
                    }
                    selectedStops.add(stop);
                    refreshLists(availableStops, selectedStops, availableList, selectedList, feedbackLabel);
                }
            });
            availableList.add(addBtn).left().fillX().padBottom(3).row();
        }

        // Rebuild selected list
        selectedList.clear();
        for (int i = 0; i < selectedStops.size(); i++) {
            Stop s = selectedStops.get(i);
            String text = (i + 1) + ". " + s.getDisplayName();
            TextButton removeBtn = new TextButton(text + "  [x]", skin);
            final int index = i;
            removeBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    selectedStops.remove(index);
                    refreshLists(availableStops, selectedStops, availableList, selectedList, feedbackLabel);
                }
            });
            selectedList.add(removeBtn).left().fillX().padBottom(3).row();
        }
        if (selectedStops.isEmpty()) {
            selectedList.add(new Label("(empty)", skin)).left();
        }
        feedbackLabel.setText("");
    }

    private boolean selectedStopsContain(List<Stop> selectedStops, Stop candidate) {
        if (selectedStops == null || candidate == null) {
            return false;
        }
        for (Stop selected : selectedStops) {
            if (selected != null
                && selected.getGridX() == candidate.getGridX()
                && selected.getGridY() == candidate.getGridY()) {
                return true;
            }
        }
        return false;
    }

    public void togglePauseMenu(){
        boolean willBeVisible = !pauseMenuWindow.isVisible();
        pauseMenuWindow.setVisible(willBeVisible);

        // Sync the GameLoop with the Menu!
        if (willBeVisible) {
            // Menu is opening: Pause the game if it is currently running
            if (gameLoop.isRunning()) {
                gameLoop.togglePause();
            }
        } else {
            // Menu is closing (Resume): Unpause the game if it is currently paused
            if (!gameLoop.isRunning()) {
                gameLoop.togglePause();
            }
        }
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

    public void updateRouteInfo(String routeSummary) {
        if (detailsLabel == null) return;
        String routeLine = (routeSummary == null)
            ? "Pending Route: None"
            : "Pending Route:\n" + routeSummary;
        detailsLabel.setText("Details:\nVehicles: 0\nMaintenance: $0\nProfit: $0\n" + routeLine);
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
                GameLauncher game =(GameLauncher) Gdx.app.getApplicationListener();

                // 2. Save a reference to the current GameScreen so we can destroy it
                Screen currentScreen = game.getScreen();

                // 3. Switch back to your friend's Main Menu
                 game.setScreen(new MainMenuScreen(game)); // UNCOMMENT THIS LATER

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
                DebugLog.debug("Shutting down game...");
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


//    ======================================================
//                      ECONOMY MENU
//    ======================================================
private Table economyMenu;

    public void showEconomyMenu(EconomyManager economy) {
        // TOGGLE
        if (economyMenu != null) {
            economyMenu.remove();
            economyMenu = null;
            return;
        }

        economyMenu = new Table();
        // Give it the same dark see-through background we used for the Game Over screen
        com.badlogic.gdx.graphics.Pixmap pixmap = new com.badlogic.gdx.graphics.Pixmap(1, 1, com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
        pixmap.setColor(new com.badlogic.gdx.graphics.Color(0.1f, 0.1f, 0.1f, 0.9f)); // Dark gray, 90% opaque
        pixmap.fill();
        economyMenu.setBackground(new com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable(new com.badlogic.gdx.graphics.Texture(pixmap)));
        pixmap.dispose();

        // Position it nicely on the screen (e.g., center-right)
        economyMenu.setSize(300, 400);
        economyMenu.setPosition(stage.getWidth() / 2f - 150, stage.getHeight() / 2f - 200);

        // --- 1. TITLE & CLOSE BUTTON ---
        Label title = new Label("Financial Dashboard", skin);
        TextButton closeBtn = new TextButton("X", skin);
        closeBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                economyMenu.remove();
                economyMenu = null;
            }
        });

        // --- 2. THE TAX SLIDER ---
        // Slider(min, max, step, vertical, skin)
        final com.badlogic.gdx.scenes.scene2d.ui.Slider taxSlider = new com.badlogic.gdx.scenes.scene2d.ui.Slider(0f, 0.50f, 0.01f, false, skin);
        taxSlider.setValue(economy.getTaxRate()); // Set to current value

        final Label taxLabel = new Label("Tax Rate: " + (int)(economy.getTaxRate() * 100) + "%", skin);

        // Listen for the slider moving
        taxSlider.addListener(new com.badlogic.gdx.scenes.scene2d.utils.ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                float newRate = taxSlider.getValue();
                taxLabel.setText("Tax Rate: " + (int)(newRate * 100) + "%");
                economy.setTaxRate(newRate); // Instantly updates the backend!
            }
        });

        // --- 3. THE TRANSACTION LEDGER ---
        Table txTable = new Table();
        java.util.List<elte.games.model.core.Economy.Transaction> history = economy.getTxHistory();

        int count = 0;
        for (int i = history.size() - 1; i >= 0 && count < 20; i--) {
            elte.games.model.core.Economy.Transaction tx = history.get(i);

            // Format: "Net Income: DELIVERY_INCOME [+$1500]"
            String amountPrefix = tx.getAmount() > 0 ? "+$" : "-$";
            Label txLabel = new Label(tx.getDescription() + " [" + amountPrefix + Math.abs(tx.getAmount()) + "]", skin);
            txLabel.setColor(tx.getAmount() > 0 ? com.badlogic.gdx.graphics.Color.GREEN : com.badlogic.gdx.graphics.Color.RED);

            txTable.add(txLabel).left().padBottom(5).row();
            count++;
        }

        // Put the table inside a ScrollPane so the player can scroll through it!
        com.badlogic.gdx.scenes.scene2d.ui.ScrollPane scrollPane = new com.badlogic.gdx.scenes.scene2d.ui.ScrollPane(txTable, skin);
        scrollPane.setFadeScrollBars(false);

        // --- 4. PACK IT ALL TOGETHER ---
        Table header = new Table();
        header.add(title).expandX().left();
        header.add(closeBtn).right();

        economyMenu.add(header).fillX().pad(10).row();
        economyMenu.add(taxLabel).padTop(10).row();
        economyMenu.add(taxSlider).width(250).padBottom(20).row();
        economyMenu.add(new Label("Recent Transactions", skin)).padBottom(10).row();
        economyMenu.add(scrollPane).width(280).height(200).padBottom(10);

        stage.addActor(economyMenu);
    }

    public void setMoneyClickListener(Runnable onClickAction) {
        // Assuming your top UI variable is called 'moneyLabel'
        if (moneyLabel != null) {
            moneyLabel.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    onClickAction.run();
                }
            });
        }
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
