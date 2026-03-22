package elte.games.view;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import elte.games.model.core.GameModel;
import com.badlogic.gdx.Gdx;

public class InputHandler implements InputProcessor {

    private OrthographicCamera camera;
    private WorldRenderer renderer;
    private GameModel model;

    private int lastMouseX;
    private int lastMouseY;
    private boolean isDragging;

    public InputHandler(WorldRenderer renderer, GameModel model) {
        this.camera = renderer.getCamera();
        this.renderer = renderer;
        this.model = model;
    }

    @Override public boolean keyDown(int i) { return false; }
    @Override public boolean keyUp(int i) { return false; }
    @Override public boolean keyTyped(char c) { return false; }
    @Override public boolean mouseMoved(int i, int i1) { return false; }
    @Override public boolean touchCancelled(int i, int i1, int i2, int i3) { return false; }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        lastMouseX = screenX;
        lastMouseY = screenY;
        isDragging = false;
        return true;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        if (model == null || model.getMap() == null) return false;

        int mapWidth = model.getMap().getWidth();
        int mapHeight = model.getMap().getHeight();

        // 1. Check if we clicked on the Professional Minimap!
        // LibGDX registers mouse Y-coordinates upside down, so we flip it to match our UI
        int invertedY = Gdx.graphics.getHeight() - screenY;

        // Match the 5f Tile Size and 20f Padding from MinimapRenderer
        float mmWidth = mapWidth * 5f;
        float mmHeight = mapHeight * 5f;

        // MINIMAP HITBOX DETECTION
        if (screenX >= 20 && screenX <= 20 + mmWidth && invertedY >= 20 && invertedY <= 20 + mmHeight) {

            // Reverse-engineer the pixel you clicked into a Map Grid Coordinate
            float clickedGridX = (screenX - 20f) / 5f;
            float clickedGridY = mapHeight - 1 - ((invertedY - 20f) / 5f);

            // Convert that grid coordinate into an Isometric World position
            Vector2 worldPos = renderer.gridToIso(clickedGridX, clickedGridY);

            // Instantly snap the main camera to that exact location!
            renderer.getCamera().position.set(worldPos.x, worldPos.y, 0);

            return true; // We handled the UI click, so DO NOT build a road here!
        }

        // 2. If we didn't click the minimap, do normal road building/demolishing
        if (!isDragging) {
            Vector2 gridPos = renderer.isoToGrid(screenX, screenY);
            int x = (int) gridPos.x;
            int y = (int) gridPos.y;

            if (button == Input.Buttons.LEFT) {
                // Left Click: Build Road
                model.getMap().addRoadByCoordinates(x, y);
            } else if (button == Input.Buttons.RIGHT) {
                // Right Click: Demolish Road
                model.getMap().removeRoadByCoordinates(x, y);
            }
        }
        return true;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        isDragging = true;

        // Unproject both points using the viewport to get flawless 1:1 camera panning
        Vector3 lastWorldPos = renderer.getViewport().unproject(new Vector3(lastMouseX, lastMouseY, 0));
        Vector3 currentWorldPos = renderer.getViewport().unproject(new Vector3(screenX, screenY, 0));

        float deltaX = lastWorldPos.x - currentWorldPos.x;
        float deltaY = lastWorldPos.y - currentWorldPos.y;

        camera.translate(deltaX, deltaY);
        camera.update();

        lastMouseX = screenX;
        lastMouseY = screenY;

        return true;
    }

    @Override
    public boolean scrolled(float amountX, float amountY) {
        if (amountY > 0) {
            camera.zoom *= 1.1f;
        } else if (amountY < 0) {
            camera.zoom *= 0.9f;
        }

        camera.zoom = Math.max(0.2f, Math.min(camera.zoom, 3.0f));
        camera.update();
        return true;
    }
}
