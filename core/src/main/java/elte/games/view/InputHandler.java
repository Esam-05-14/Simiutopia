package elte.games.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import elte.games.model.core.GameModel;
import elte.games.model.core.enums.BridgeType;

import java.util.ArrayList;
import java.util.List;

public class InputHandler extends InputAdapter {

    // --- UNIFIED STATE MACHINE ---
    public enum InputMode { CAMERA_DRAG, BUILD_ROAD, BUILD_BRIDGE, SPAWN_VEHICLE }
    private InputMode currentMode = InputMode.CAMERA_DRAG;

    private final GameModel model;
    private final WorldRenderer renderer;

    // --- Camera Trackers ---
    private float lastMouseX, lastMouseY;
    private float touchDownX, touchDownY;
    private boolean isDraggingCamera = false;

    // --- Unified Tracker for Shadows (Used for both Roads and Bridges) ---
    private Vector2 roadStartTile = null;
    private BridgeType selectedBridgeType = null;




    // --- Isometric Math Calibration ---
    private static final float TILE_WIDTH = 132f;
    private static final float TILE_HEIGHT = 66f;
    private static final float Y_OFFSET = 33f;
    private static final float X_OFFSET = 0f;
    private final Vector3 unprojected = new Vector3();

    public InputHandler(GameModel model, WorldRenderer renderer) {
        this.model = model;
        this.renderer = renderer;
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

            // --- NEW AAA TRAFFIC SPAWNER ---
            // --- NEW AAA TRAFFIC SPAWNER ---
            if (currentMode == InputMode.SPAWN_VEHICLE) {
                if (model.getMap().getTile(x, y) instanceof elte.games.model.core.map.RoadTile) {

                    // --- AAA ANTI-STACKING CHECK ---
                    boolean isOccupied = false;
                    for (elte.games.model.core.Transport.Vehicle v : model.getVehicles()) {
                        // Check if any car is already occupying this exact grid coordinate
                        if (Math.round(v.targetX) == x && Math.round(v.targetY) == y) {
                            isOccupied = true;
                            break;
                        }
                    }

                    if (isOccupied) {
                        System.out.println("Traffic Jam! You cannot spawn a car on top of another car.");
                    } else {
                        model.getVehicles().add(new elte.games.model.core.Transport.Truck(x, y));
                        System.out.println("Vroom! Vehicle spawned successfully at " + x + ", " + y);
                    }

                } else {
                    System.out.println("Error: Vehicles can only be spawned on roads or bridges!");
                }
                return; // Stop running the rest of the method!
            }
            // -------------------------------

            // If we are NOT spawning a vehicle, do the normal road/bridge building:
            if (currentMode != InputMode.BUILD_ROAD && currentMode != InputMode.BUILD_BRIDGE) return;

            if (roadStartTile == null) {
                // Click 1: Lock starting point
                roadStartTile = new Vector2(x, y);
                updatePreviewPath(screenX, screenY);
            } else {
                // Click 2: Build the path!
                List<Vector2> finalPath = model.getMap().getPreviewPath();
                if (finalPath != null) {
                    for (Vector2 p : finalPath) {
                        model.getMap().addRoadByCoordinates((int)p.x, (int)p.y);
                    }
                }
                roadStartTile = null;
                model.getMap().getPreviewPath().clear();
                System.out.println("Blueprint built successfully!");

                model.getMap().updateAllRoadConnections();
            }
        } else if (button == Input.Buttons.RIGHT) {
            if ((currentMode == InputMode.BUILD_ROAD || currentMode == InputMode.BUILD_BRIDGE) && roadStartTile != null) {
                roadStartTile = null;
                model.getMap().getPreviewPath().clear();
            } else {
                model.getMap().removeRoadByCoordinates(x, y);
                model.getMap().updateAllRoadConnections();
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
}
