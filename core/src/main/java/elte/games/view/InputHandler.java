package elte.games.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.math.Vector2;
import elte.games.model.core.GameModel;

import java.util.ArrayList;
import java.util.List;

public class InputHandler implements InputProcessor {
    private final GameModel model;
    private final WorldRenderer renderer;

    private float lastMouseX, lastMouseY;
    private float touchDownX, touchDownY;
    private boolean isDraggingCamera = false;

    // --- AAA BLUEPRINT PREVIEW SYSTEM ---
    public boolean isBuildModeActive = false; // Only true when the UI button is clicked!
    private Vector2 roadStartTile = null;

    public InputHandler(GameModel model, WorldRenderer renderer) {
        this.model = model;
        this.renderer = renderer;
    }

    // Call this from your GameHUD when the user clicks the "Build Road" button!
    public void toggleBuildMode() {
        this.isBuildModeActive = !this.isBuildModeActive;
        this.roadStartTile = null;
        if (model.getMap() != null) model.getMap().getPreviewPath().clear();
        System.out.println("Build Mode Active: " + this.isBuildModeActive);
    }

    @Override
    public boolean mouseMoved(int screenX, int screenY) {
        // As the user moves the mouse, update the shadow preview!
        if (isBuildModeActive && roadStartTile != null) {
            updatePreviewPath(screenX, screenY);
        }
        return false;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (handleMinimapClick(screenX, screenY)) return true;
        touchDownX = screenX; touchDownY = screenY;
        lastMouseX = screenX; lastMouseY = screenY;
        isDraggingCamera = false;
        return true;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        float deltaX = Math.abs(screenX - touchDownX);
        float deltaY = Math.abs(screenY - touchDownY);

        if (deltaX > 5 || deltaY > 5) {
            isDraggingCamera = true;
            // Panning Camera
            if (Gdx.input.isButtonPressed(Input.Buttons.LEFT) || Gdx.input.isButtonPressed(Input.Buttons.MIDDLE)) {
                float panX = (screenX - lastMouseX) * renderer.getCamera().zoom;
                float panY = (screenY - lastMouseY) * renderer.getCamera().zoom;
                renderer.getCamera().translate(-panX, panY);
            }
        }

        // Keep the shadow updating even if we drag the camera
        if (isBuildModeActive && roadStartTile != null) {
            updatePreviewPath(screenX, screenY);
        }

        lastMouseX = screenX; lastMouseY = screenY;
        return true;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        if (isDraggingCamera) { isDraggingCamera = false; return true; }
        if (!handleMinimapClick(screenX, screenY)) handleRoadAction(screenX, screenY, button);
        return true;
    }

    private void handleRoadAction(int screenX, int screenY, int button) {
        if (model == null || model.getMap() == null) return;
        Vector2 gridPos = renderer.isoToGrid(screenX, screenY);
        int x = (int) gridPos.x; int y = (int) gridPos.y;

        if (button == Input.Buttons.LEFT) {
            if (!isBuildModeActive) return; // Do nothing if Build UI isn't selected!

            if (roadStartTile == null) {
                // CLICK 1: Lock Start Point and show the shadow
                roadStartTile = new Vector2(x, y);
                updatePreviewPath(screenX, screenY);
            } else {
                // CLICK 2 (OK): Loop through the shadow and build the real roads!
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
            if (isBuildModeActive && roadStartTile != null) {
                // Cancel the shadow if we change our mind
                roadStartTile = null;
                model.getMap().getPreviewPath().clear();
            } else {
                model.getMap().removeRoadByCoordinates(x, y); // Normal Demolish
            }
        }
    }

    private void updatePreviewPath(int screenX, int screenY) {
        Vector2 gridPos = renderer.isoToGrid(screenX, screenY);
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
            return true;
        }
        return false;
    }

    @Override public boolean keyDown(int keycode) { return false; }
    @Override public boolean keyUp(int keycode) { return false; }
    @Override public boolean keyTyped(char character) { return false; }
    @Override public boolean scrolled(float amountX, float amountY) {
        renderer.getCamera().zoom += amountY * 0.1f;
        if (renderer.getCamera().zoom < 0.2f) renderer.getCamera().zoom = 0.2f;
        if (renderer.getCamera().zoom > 3.0f) renderer.getCamera().zoom = 3.0f;
        return true;
    }
    @Override public boolean touchCancelled(int screenX, int screenY, int pointer, int button) { return false; }
}
