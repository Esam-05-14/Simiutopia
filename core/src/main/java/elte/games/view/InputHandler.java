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
    public enum InputMode { CAMERA_DRAG, BUILD_ROAD, BUILD_BRIDGE }
    private InputMode currentMode = InputMode.CAMERA_DRAG;

    private final GameModel model;
    private final WorldRenderer renderer;

    // --- Camera Trackers ---
    private float lastMouseX, lastMouseY;
    private float touchDownX, touchDownY;
    private boolean isDraggingCamera = false;

    // --- Road Trackers ---
    private Vector2 roadStartTile = null;

    // --- Bridge Trackers ---
    private BridgeType selectedBridgeType = null;
    private int startGridX = -1;
    private int startGridY = -1;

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

    // For the Road UI Button
    public void toggleBuildMode() {
        if (currentMode == InputMode.BUILD_ROAD) {
            currentMode = InputMode.CAMERA_DRAG;
            roadStartTile = null;
            if (model.getMap() != null) model.getMap().getPreviewPath().clear();
        } else {
            currentMode = InputMode.BUILD_ROAD;
            roadStartTile = null;
            startGridX = -1; // clear bridge data just in case
        }
        System.out.println("Mode switched to: " + currentMode);
    }

    // For the Bridge UI Button
    public void setMode(InputMode mode, BridgeType bridgeType) {
        this.currentMode = mode;
        this.selectedBridgeType = bridgeType;
        this.startGridX = -1;
        this.roadStartTile = null;
        if (model.getMap() != null) model.getMap().getPreviewPath().clear();
        System.out.println("Mode switched to: " + currentMode + " [" + bridgeType + "]");
    }

    // -------------------------------------------------------------------------
    //  ISOMETRIC MATH (Now used by both Roads and Bridges!)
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
        if (currentMode == InputMode.BUILD_ROAD && roadStartTile != null) {
            updatePreviewPath(screenX, screenY);
        }
        return false;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (handleMinimapClick(screenX, screenY)) return true;

        // Record generic click data for camera dragging
        touchDownX = screenX; 
        touchDownY = screenY;
        lastMouseX = screenX; 
        lastMouseY = screenY;
        isDraggingCamera = false;

        // If Bridge mode, record the start tile!
        if (currentMode == InputMode.BUILD_BRIDGE && button == Input.Buttons.LEFT) {
            Vector2 gridPos = screenToGrid(screenX, screenY);
            startGridX = (int) gridPos.x;
            startGridY = (int) gridPos.y;
        }

        return true;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        float deltaX = Math.abs(screenX - touchDownX);
        float deltaY = Math.abs(screenY - touchDownY);

        // If we drag far enough, lock into Camera Dragging mode so we don't accidentally build
        if (deltaX > 5 || deltaY > 5) {
            isDraggingCamera = true;
            
            if (Gdx.input.isButtonPressed(Input.Buttons.LEFT) || Gdx.input.isButtonPressed(Input.Buttons.MIDDLE)) {
                float panX = (screenX - lastMouseX) * renderer.getCamera().zoom;
                float panY = (screenY - lastMouseY) * renderer.getCamera().zoom;
                renderer.getCamera().translate(-panX, panY);
                renderer.getCamera().update();
            }
        }

        // Keep the road shadow updating even if the camera moves
        if (currentMode == InputMode.BUILD_ROAD && roadStartTile != null) {
            updatePreviewPath(screenX, screenY);
        }

        lastMouseX = screenX; 
        lastMouseY = screenY;
        return true;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        // 1. If we were panning the camera, stop panning and don't build anything.
        if (isDraggingCamera) { 
            isDraggingCamera = false; 
            return true; 
        }

        // 2. Ignore if we clicked the minimap
        if (handleMinimapClick(screenX, screenY)) return true;

        // 3. Handle specific build modes
        if (currentMode == InputMode.BUILD_ROAD || button == Input.Buttons.RIGHT) {
            handleRoadAction(screenX, screenY, button);
        } 
        else if (currentMode == InputMode.BUILD_BRIDGE && startGridX != -1) {
            handleBridgeAction(screenX, screenY);
        }

        return true;
    }

    // -------------------------------------------------------------------------
    //  BUILDING LOGIC
    // -------------------------------------------------------------------------

    private void handleBridgeAction(int screenX, int screenY) {
        Vector2 endPos = screenToGrid(screenX, screenY);
        int endGridX = (int) endPos.x;
        int endGridY = (int) endPos.y;

        // Auto-Snap Math
        int deltaX = Math.abs(startGridX - endGridX);
        int deltaY = Math.abs(startGridY - endGridY);

        if (deltaX > deltaY) endGridY = startGridY; 
        else                 endGridX = startGridX;

        model.getMap().buildBridge(startGridX, startGridY, endGridX, endGridY, selectedBridgeType);

        // Reset
        startGridX = -1;
        startGridY = -1;
        currentMode = InputMode.CAMERA_DRAG; 
    }

    private void handleRoadAction(int screenX, int screenY, int button) {
        if (model == null || model.getMap() == null) return;
        
        Vector2 gridPos = screenToGrid(screenX, screenY);
        int x = (int) gridPos.x; 
        int y = (int) gridPos.y;

        if (button == Input.Buttons.LEFT) {
            if (currentMode != InputMode.BUILD_ROAD) return; 

            if (roadStartTile == null) {
                roadStartTile = new Vector2(x, y);
                updatePreviewPath(screenX, screenY);
            } else {
                List<Vector2> finalPath = model.getMap().getPreviewPath();
                if (finalPath != null) {
                    for (Vector2 p : finalPath) {
                        model.getMap().addRoadByCoordinates((int)p.x, (int)p.y);
                    }
                }
                roadStartTile = null;
                model.getMap().getPreviewPath().clear();
                System.out.println("Blueprint built successfully!");
            }
        } else if (button == Input.Buttons.RIGHT) {
            if (currentMode == InputMode.BUILD_ROAD && roadStartTile != null) {
                roadStartTile = null;
                model.getMap().getPreviewPath().clear();
            } else {
                model.getMap().removeRoadByCoordinates(x, y); 
            }
        }
    }

    private void updatePreviewPath(int screenX, int screenY) {
        Vector2 gridPos = screenToGrid(screenX, screenY);
        List<Vector2> path = new ArrayList<>();

        int startX = (int) roadStartTile.x; int startY = (int) roadStartTile.y;
        int endX = (int) gridPos.x; int endY = (int) gridPos.y;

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
            
            // Uses the renderer's gridToIso to move the camera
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