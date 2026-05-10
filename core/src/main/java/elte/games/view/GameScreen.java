package elte.games.view;

import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.GL20;
import elte.games.GameLauncher;
import elte.games.model.core.GameLoop;
import elte.games.model.core.GameModel;
import elte.games.commands.GameplayActionService;
import elte.games.commands.GameplayCommands;

public class GameScreen implements Screen {
    private GameModel model;
    private WorldRenderer renderer;
    private GameHUD hud;
    private MinimapRenderer minimap;
    private InputHandler inputHandler;
    private GameLoop gameLoop;
    private GameplayCommands gameplayCommands;
    private final GameLauncher mainGame; // Your main LibGDX Game class


    // Update the constructor to require the GameModel!
    public GameScreen(GameLauncher mainGame, GameModel loadedModel) {
        this.mainGame = mainGame;
        this.model = loadedModel;
        this.renderer = new WorldRenderer();
        this.minimap = new MinimapRenderer();

        // 1. Initialize the GameLoop first
        this.gameLoop = new GameLoop(model);
        this.gameplayCommands = new GameplayActionService(model);

        // 2. Initialize the updated InputHandler (requires model and renderer)
        this.inputHandler = new InputHandler(model, renderer, gameplayCommands);

        renderer.setInputHandler(inputHandler);

        // 3. Initialize the HUD with the loop and input handler
        this.hud = new GameHUD(gameLoop, inputHandler);
        hud.setMoneyClickListener(new Runnable() {
            @Override
            public void run() {
                // Pass the economy manager directly to the HUD to build the menu!
                hud.showEconomyMenu(model.getEconomy());
            }
        });
    }

    @Override
    public void show() {
        InputMultiplexer multiplexer = new InputMultiplexer();

        // UI gets input priority
        multiplexer.addProcessor(hud.getStage());

        // Escape key for Pause Menu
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

        // Map interactions (Roads, Bridges, Camera) get input last
        multiplexer.addProcessor(inputHandler);

        Gdx.input.setInputProcessor(multiplexer);
    }

    @Override
    public void render(float delta) {
        // --- THE NEW BANKRUPTCY CHECK ---
        if (model.isGameOver()) {
            // Freeze the game and pop up the UI!
            if (!hud.isGameOverDisplayed()) {
                hud.showGameOverOverlay();
            }
        } else {
            // 1. Update Game Logic (ONLY if they are still alive!)
            gameLoop.update(delta);
        }

        // 2. Update HUD Labels
        String currentTimeText = model.getTime().getFormattedDate();
        hud.updateDateLabel(currentTimeText);
        hud.syncStopModeIndicator(inputHandler.isStopPlacementModeEnabled());
        hud.updateRouteInfo(inputHandler.getPendingRouteSummary());
        long currentBalance = model.getEconomy().getBalance();

        // Assuming the player always starts a new game with $500,000
        // (You might need to adjust this if you track starting balance differently)
        long startingBalance = 500000L;

        int activeVehicles = model.getVehicles().size();
        long maintenance = model.getTotalDailyMaintenance();

        // --- NEW: PUSH TO HUD ---
        // 1. Update the top-left details box
        hud.updateDetails(currentBalance, startingBalance, activeVehicles, maintenance);
        hud.updateMoneyLabel(currentBalance);
        hud.updateDetails( currentBalance,model.getStartingBalance(), model.getVehicles().size(),model.getTotalDailyMaintenance());
        // 3. Clear Screen
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.15f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // 4. Draw the 2.5D Map and Vehicles
        renderer.render(model, delta);

        // 5. Draw the Minimap overlay (Using the new signature from your teammate's branch)
        minimap.render(model, renderer);

        // 6. Draw the UI (Money, Buttons) on top of everything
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
