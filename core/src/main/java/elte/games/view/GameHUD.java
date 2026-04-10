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
import elte.games.model.core.Transport.Stop;
import elte.games.model.core.enums.BridgeType;
import elte.games.model.core.enums.GameSpeed;

import java.util.ArrayList;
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
    private Table pauseMenuWindow;
    private Table routeDialog;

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
                showRouteAssignmentDialog();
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

    private void showRouteAssignmentDialog() {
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
                    String routeName = "Route " + System.currentTimeMillis() % 1000;
                    inputHandler.createRouteFromStops(routeName, selectedStops);
                    hideRouteAssignmentDialog();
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
