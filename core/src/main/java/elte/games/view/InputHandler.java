package elte.games.view;

import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector3;
import elte.games.model.core.enums.BridgeType;
import elte.games.model.core.map.Map;

public class InputHandler extends InputAdapter {

    public enum InputMode { CAMERA_DRAG, BUILD_ROAD, BUILD_BRIDGE }

    private OrthographicCamera camera;
    private Map map;

    // --- State Trackers ---
    private InputMode currentMode = InputMode.CAMERA_DRAG;
    private BridgeType selectedBridgeType = null;

    // --- Bridge Dragging Trackers ---
    private int startGridX = -1;
    private int startGridY = -1;

    // --- Camera Dragging Trackers (From your old code!) ---
    private int lastMouseX;
    private int lastMouseY;

    // For math conversions
    private final Vector3 unprojected = new Vector3();

    // The dimensions of your diamond tiles in pixels
    private static final float TILE_WIDTH = 132f;
    private static final float TILE_HEIGHT = 66f;

    // --- CALIBRATION OFFSETS ---
    // Subtracting the 33 pixels of brown dirt so the math only looks at the green grass
    private static final float Y_OFFSET = 33f;

    // If it is still shifted left/right, you can tweak this.
    // Renderers often shift X by half a tile (66f), but try 0f first!
    private static final float X_OFFSET = 0f;

    public InputHandler(OrthographicCamera camera, Map map) {

        this.camera = camera;
        this.map = map;
    }
    // Call this from your GameHUD when a UI button is clicked
    public void setMode(InputMode mode, BridgeType bridgeType) {
        this.currentMode = mode;
        this.selectedBridgeType = bridgeType;
        this.startGridX = -1; // Reset dragging just in case
    }
    /**
     * Converts a screen pixel click into an X/Y Map Grid Coordinate
     */
    private int[] screenToGrid(int screenX, int screenY) {
        unprojected.set(screenX, screenY, 0);
        camera.unproject(unprojected);

        float worldX = unprojected.x - X_OFFSET;
        float worldY = unprojected.y - Y_OFFSET;

        int gridX = (int) Math.floor((worldX / (TILE_WIDTH / 2f) + worldY / (TILE_HEIGHT / 2f)) / 2f);
        int gridY = (int) Math.floor((worldY / (TILE_HEIGHT / 2f) - worldX / (TILE_WIDTH / 2f)) / 2f);

        return new int[]{gridX, gridY};
    }
    @Override
    public boolean keyDown(int i) {
        return false;
    }

    @Override
    public boolean keyUp(int i) {
        return false;
    }

    @Override
    public boolean keyTyped(char c) {
        return false;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (currentMode == InputMode.CAMERA_DRAG) {
            // Record where the mouse was when clicked
            lastMouseX = screenX;
            lastMouseY = screenY;
            return true;
        }

        if (currentMode == InputMode.BUILD_BRIDGE) {
            // Record where the player STARTED the bridge
            int[] gridPos = screenToGrid(screenX, screenY);
            startGridX = gridPos[0];
            startGridY = gridPos[1];

            System.out.println("Mouse thinks you clicked Grid -> X: " + startGridX + ", Y: " + startGridY);
            return true;
        }

        return false;
    }
    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        if (currentMode == InputMode.BUILD_BRIDGE && startGridX != -1) {

            int[] endPos = screenToGrid(screenX, screenY);
            int endGridX = endPos[0];
            int endGridY = endPos[1];

            // --- THE AUTO-SNAP FIX ---
            // Figure out which direction the player dragged the furthest
            int deltaX = Math.abs(startGridX - endGridX);
            int deltaY = Math.abs(startGridY - endGridY);

            // Force the line to be perfectly straight along the longest axis
            if (deltaX > deltaY) {
                endGridY = startGridY; // Lock the Y axis
            } else {
                endGridX = startGridX; // Lock the X axis
            }
            // -------------------------

            // Attempt to build it with the newly snapped coordinates!
            map.buildBridge(startGridX, startGridY, endGridX, endGridY, selectedBridgeType);

            startGridX = -1;
            startGridY = -1;
            currentMode = InputMode.CAMERA_DRAG;
            return true;
        }
        return false;
    }

    @Override
    public boolean touchCancelled(int i, int i1, int i2, int i3) {
        return false;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        if (currentMode == InputMode.CAMERA_DRAG) {
            // Your exact working camera math!
            float deltaX = lastMouseX - screenX;
            float deltaY = screenY - lastMouseY;

            camera.translate(deltaX * camera.zoom, deltaY * camera.zoom);
            camera.update();

            lastMouseX = screenX;
            lastMouseY = screenY;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseMoved(int i, int i1) {
        return false;
    }

    @Override
    public boolean scrolled(float amountX, float amountY) {
        // amountY is usually 1 (scroll down) or -1 (scroll up)
        // Increase or decrease zoom by 10%
        if (amountY > 0) {
            camera.zoom *= 1.1f; // Zoom out
        } else if (amountY < 0) {
            camera.zoom *= 0.9f; // Zoom in
        }

        // Prevent zooming in too far or zooming out into the void
        camera.zoom = Math.max(0.2f, Math.min(camera.zoom, 3.0f));
        camera.update();
        return true;
    }
}
