package elte.games.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import elte.games.model.core.GameModel;
import elte.games.model.core.Transport.Stop;
import elte.games.model.core.commands.ActionResult;
import elte.games.model.core.commands.GameplayCommands;
import elte.games.model.core.commands.GridPoint;
import elte.games.model.core.enums.BridgeType;
import elte.games.model.core.map.Tile;

import java.util.ArrayList;
import java.util.List;

public class InputHandler extends InputAdapter {

    // --- UNIFIED STATE MACHINE ---
    public enum InputMode { CAMERA_DRAG, BUILD_ROAD, BUILD_BRIDGE, SPAWN_VEHICLE, PLACE_STOP, ASSIGN_ROUTE }
    private InputMode currentMode = InputMode.CAMERA_DRAG;

    private final GameModel model;
    private final WorldRenderer renderer;
    private final GameplayCommands gameplayCommands;

    // --- Camera Trackers ---
    private float lastMouseX, lastMouseY;
    private float touchDownX, touchDownY;
    private boolean isDraggingCamera = false;

    // --- Unified Tracker for Shadows (Used for both Roads and Bridges) ---
    private Vector2 roadStartTile = null;
    private BridgeType selectedBridgeType = null;

    // --- Vehicle Dealership Trackers ---
    private String pendingVehicleClass;
    private String pendingCargo;
    private String pendingLevel;
    private String pendingRouteName;

    // --- Isometric Math Calibration ---
    private static final float TILE_WIDTH = 132f;
    private static final float TILE_HEIGHT = 66f;
    private static final float Y_OFFSET = 33f;
    private static final float X_OFFSET = 0f;
    private final Vector3 unprojected = new Vector3();

    public InputHandler(GameModel model, WorldRenderer renderer, GameplayCommands gameplayCommands) {
        this.model = model;
        this.renderer = renderer;
        this.gameplayCommands = gameplayCommands;
    }

    // -------------------------------------------------------------------------
    //  MODE TOGGLES (Called by UI Buttons)
    // -------------------------------------------------------------------------

    public void toggleBuildMode() {
        if (currentMode == InputMode.BUILD_ROAD) {
            currentMode = InputMode.CAMERA_DRAG;
            roadStartTile = null;
            if (model.getMap() != null) model.getMap().getPreviewPath().clear();
        } else {
            currentMode = InputMode.BUILD_ROAD;
            roadStartTile = null;
        }
        System.out.println("Mode switched to: " + currentMode);
    }

    public void setMode(InputMode mode, BridgeType bridgeType) {
        this.currentMode = mode;
        this.selectedBridgeType = bridgeType;
        this.roadStartTile = null; // Reset unified tracker
        if (model.getMap() != null) model.getMap().getPreviewPath().clear();
        System.out.println("Mode switched to: " + currentMode + " [" + bridgeType + "]");
    }

    public boolean toggleStopPlacementMode() {
        if (currentMode == InputMode.PLACE_STOP) {
            setMode(InputMode.CAMERA_DRAG, null);
            return false;
        }
        setMode(InputMode.PLACE_STOP, null);
        return true;
    }

    public boolean isStopPlacementModeEnabled() {
        return currentMode == InputMode.PLACE_STOP;
    }

    // -------------------------------------------------------------------------
    //  ISOMETRIC MATH
    // -------------------------------------------------------------------------
    private Vector2 screenToGrid(int screenX, int screenY) {
        unprojected.set(screenX, screenY, 0);
        renderer.getCamera().unproject(unprojected);

        float worldX = unprojected.x - X_OFFSET;
        float worldY = unprojected.y - Y_OFFSET;

        int gridX = (int) Math.floor((worldX / (TILE_WIDTH / 2f) + worldY / (TILE_HEIGHT / 2f)) / 2f);
        int gridY = (int) Math.floor((worldY / (TILE_HEIGHT / 2f) - worldX / (TILE_WIDTH / 2f)) / 2f);

        return new Vector2(gridX, gridY);
    }

    // -------------------------------------------------------------------------
    //  INPUT EVENTS
    // -------------------------------------------------------------------------

    @Override
    public boolean mouseMoved(int screenX, int screenY) {
        // TRIGGER SHADOW FOR BOTH ROADS AND BRIDGES!
        if ((currentMode == InputMode.BUILD_ROAD || currentMode == InputMode.BUILD_BRIDGE) && roadStartTile != null) {
            updatePreviewPath(screenX, screenY);
        }
        return false;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (handleMinimapClick(screenX, screenY)) return true;

        touchDownX = screenX;
        touchDownY = screenY;
        lastMouseX = screenX;
        lastMouseY = screenY;
        isDraggingCamera = false;


        return true;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        float deltaX = Math.abs(screenX - touchDownX);
        float deltaY = Math.abs(screenY - touchDownY);

        if (deltaX > 5 || deltaY > 5) {
            isDraggingCamera = true;

            boolean canPan = (currentMode == InputMode.CAMERA_DRAG && Gdx.input.isButtonPressed(Input.Buttons.LEFT))
                || Gdx.input.isButtonPressed(Input.Buttons.MIDDLE);

            if (canPan) {
                float panX = (screenX - lastMouseX) * renderer.getCamera().zoom;
                float panY = (screenY - lastMouseY) * renderer.getCamera().zoom;
                renderer.getCamera().translate(-panX, panY);
                renderer.getCamera().update();
            }
        }

        // TRIGGER SHADOW DRAG FOR BOTH ROADS AND BRIDGES!
        if ((currentMode == InputMode.BUILD_ROAD || currentMode == InputMode.BUILD_BRIDGE) && roadStartTile != null) {
            updatePreviewPath(screenX, screenY);
        }

        lastMouseX = screenX;
        lastMouseY = screenY;
        return true;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        if (isDraggingCamera && currentMode == InputMode.CAMERA_DRAG) {
            isDraggingCamera = false;
            return true;
        }
        isDraggingCamera = false;

        if (handleMinimapClick(screenX, screenY)) return true;

        // --- FIX: Added SPAWN_VEHICLE to the allowed click list! ---
        if (currentMode == InputMode.BUILD_ROAD ||
            currentMode == InputMode.BUILD_BRIDGE ||
            currentMode == InputMode.SPAWN_VEHICLE ||
            currentMode == InputMode.PLACE_STOP ||
            currentMode == InputMode.ASSIGN_ROUTE ||
            button == Input.Buttons.RIGHT) {

            handleBuildAction(screenX, screenY, button);
        }

        return true;
    }

    // -------------------------------------------------------------------------
    //  BUILDING LOGIC
    // -------------------------------------------------------------------------

    private void handleBuildAction(int screenX, int screenY, int button) {
        if (model == null || model.getMap() == null) return;

        Vector2 gridPos = screenToGrid(screenX, screenY);
        int x = (int) gridPos.x;
        int y = (int) gridPos.y;

        if (button == Input.Buttons.LEFT) {
            if (currentMode == InputMode.ASSIGN_ROUTE) {
                ActionResult result = gameplayCommands.addStopToRoute(x, y);
                System.out.println(result.message());
                return;
            }

            if (currentMode == InputMode.PLACE_STOP) {
                ActionResult result = gameplayCommands.placeStop(x, y);
                System.out.println(result.message());
                return;
            }

            if (currentMode == InputMode.SPAWN_VEHICLE) {
                ActionResult result;
                if (pendingVehicleClass != null) {
                    result = gameplayCommands.spawnVehicle(x, y, pendingVehicleClass, pendingCargo, pendingLevel, pendingRouteName);
                    pendingVehicleClass = null;
                    pendingCargo = null;
                    pendingLevel = null;
                    pendingRouteName = null;
                } else {
                    result = gameplayCommands.spawnVehicle(x, y);
                }
                System.out.println(result.message());
                return;
            }

            // If we are NOT spawning a vehicle, do the normal road/bridge building:
            if (currentMode != InputMode.BUILD_ROAD && currentMode != InputMode.BUILD_BRIDGE) return;

            if (roadStartTile == null) {
                // Click 1: Lock starting point
                roadStartTile = new Vector2(x, y);
                updatePreviewPath(screenX, screenY);
            } else {
                // Click 2: Build the path!
                List<Vector2> finalPath = model.getMap().getPreviewPath();
                ActionResult result;
                if (currentMode == InputMode.BUILD_BRIDGE) {
                    result = gameplayCommands.buildBridgePath(toGridPoints(finalPath), selectedBridgeType);
                } else {
                    result = gameplayCommands.buildRoadPath(toGridPoints(finalPath));
                }
                roadStartTile = null;
                model.getMap().getPreviewPath().clear();
                System.out.println(result.message());
            }
        } else if (button == Input.Buttons.RIGHT) {
            if ((currentMode == InputMode.BUILD_ROAD || currentMode == InputMode.BUILD_BRIDGE) && roadStartTile != null) {
                roadStartTile = null;
                model.getMap().getPreviewPath().clear();
            }
            else if (currentMode != InputMode.CAMERA_DRAG) {
                setMode(InputMode.CAMERA_DRAG, null);
                System.out.println("[Cancel] Unequipped tool. Returned to CAMERA_DRAG.");
            }
            else {
                ActionResult forestResult = gameplayCommands.clearForest(x, y);
                System.out.println(forestResult.message());
                if (!forestResult.success()) {
                    // If there was no forest there (or we couldn't afford it), try deleting a road instead
                    ActionResult roadResult = gameplayCommands.removeRoad(x, y);
                }
            }
        }
    }

    private void updatePreviewPath(int screenX, int screenY) {
        Vector2 gridPos = screenToGrid(screenX, screenY);
        List<Vector2> path = new ArrayList<>();

        int startX = (int) roadStartTile.x; int startY = (int) roadStartTile.y;
        int endX = (int) gridPos.x; int endY = (int) gridPos.y;

        if (currentMode == InputMode.BUILD_BRIDGE) {
            // --- STRICT STRAIGHT LINE MATH FOR BRIDGES ---
            int diffX = Math.abs(endX - startX);
            int diffY = Math.abs(endY - startY);

            // Lock to horizontal or vertical
            if (diffX > diffY) endY = startY;
            else               endX = startX;

            int currX = startX; int currY = startY;
            path.add(new Vector2(currX, currY));

            while (currX != endX || currY != endY) {
                if (currX != endX) currX += (currX < endX) ? 1 : -1;
                if (currY != endY) currY += (currY < endY) ? 1 : -1;
                path.add(new Vector2(currX, currY));
            }

        } else {
            // --- YOUR EXACT ORIGINAL MATH FOR ROADS ---
            int currX = startX; int currY = startY;
            path.add(new Vector2(currX, currY));

            while (currX != endX) {
                currX += (currX < endX) ? 1 : -1;
                path.add(new Vector2(currX, currY));
            }
            while (currY != endY) {
                currY += (currY < endY) ? 1 : -1;
                path.add(new Vector2(currX, currY));
            }
        }

        model.getMap().setPreviewPath(path);
    }

    public String validateRouteName(String name) {
        if (name == null || name.trim().isEmpty()) return "Route name cannot be empty.";
        if (model.isRouteNameTaken(name.trim())) return "Route name '" + name.trim() + "' is already taken.";
        return null; // null means valid
    }

    public List<Stop> getAvailableStops() {
        return gameplayCommands.getAvailableStops();
    }

    public ActionResult createRouteFromStops(String routeName, List<Stop> stops) {
        return gameplayCommands.createRouteFromStops(routeName, stops);
    }

    public String getPendingRouteSummary() {
        return gameplayCommands.getPendingRouteSummary();
    }

    public List<String> getAllRouteNames() {
        List<String> names = new ArrayList<>();
        if (model.getAllRoutes() != null) {
            for (elte.games.model.core.Transport.Route r : model.getAllRoutes()) {
                names.add(r.getName());
            }
        }
        return names;
    }

    public void prepareVehicleSpawn(String vClass, String cargo, String level, String routeName) {
        this.pendingVehicleClass = vClass;
        this.pendingCargo = cargo;
        this.pendingLevel = level;
        this.pendingRouteName = routeName;
        setMode(InputMode.SPAWN_VEHICLE, null);
    }

    public ActionResult spawnVehicleOnRoute(String vehicleClass, String cargo, String level, String routeName) {
        return gameplayCommands.spawnVehicleOnRoute(vehicleClass, cargo, level, routeName);
    }

    public void toggleAssignRouteMode() {
        if (currentMode == InputMode.ASSIGN_ROUTE) {
            setMode(InputMode.CAMERA_DRAG, null);
            System.out.println("[UI] Toggled OFF Route Assignment Mode.");
        } else {
            setMode(InputMode.ASSIGN_ROUTE, null);
            // Tell the service to create a fresh clipboard!
            System.out.println("[UI] Toggled ON Route Assignment Mode!");
            gameplayCommands.startNewRoute("Custom Route " + System.currentTimeMillis() % 1000);
        }
    }

    private List<GridPoint> toGridPoints(List<Vector2> path) {
        List<GridPoint> points = new ArrayList<>();
        if (path == null) {
            return points;
        }
        for (Vector2 p : path) {
            points.add(new GridPoint((int) p.x, (int) p.y));
        }
        return points;
    }

    // -------------------------------------------------------------------------
    //  MINIMAP & SCROLLING
    // -------------------------------------------------------------------------

    private boolean handleMinimapClick(int screenX, int screenY) {
        if (model == null || model.getMap() == null) return false;
        int invertedY = Gdx.graphics.getHeight() - screenY;
        float mmWidth = model.getMap().getWidth() * 2f;
        float mmHeight = model.getMap().getHeight() * 2f;

        if (screenX >= 20 && screenX <= 20 + mmWidth && invertedY >= 20 && invertedY <= 20 + mmHeight) {
            float clickedGridX = (screenX - 20f) / 2f;
            float clickedGridY = model.getMap().getHeight() - 1 - ((invertedY - 20f) / 2f);

            Vector2 worldPos = renderer.gridToIso(clickedGridX, clickedGridY);
            renderer.getCamera().position.set(worldPos.x, worldPos.y, 0);
            renderer.getCamera().update();
            return true;
        }
        return false;
    }

    @Override
    public boolean scrolled(float amountX, float amountY) {
        renderer.getCamera().zoom += amountY * 0.1f;
        if (renderer.getCamera().zoom < 0.2f) renderer.getCamera().zoom = 0.2f;
        if (renderer.getCamera().zoom > 3.0f) renderer.getCamera().zoom = 3.0f;
        renderer.getCamera().update();
        return true;
    }

//    public boolean hoverOver(int screenX, int screenY){
//        Vector2 gridPos = screenToGrid(screenX, screenY);
//        int x = (int) gridPos.x;
//        int y = (int) gridPos.y;
//        Tile prevTile =model.getMap().getTile(x,y);
//        model.getMap().setTile(x,y,null);
//        try {
//            wait(10);
//            return true;
//        }catch (Exception e){
//            return false;
//        }
//    }

}
