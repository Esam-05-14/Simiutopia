package elte.games.view;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import elte.games.model.core.GameModel;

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
        if (!isDragging && button == Input.Buttons.LEFT) {
            Vector2 gridPos = renderer.isoToGrid(screenX, screenY);
            int x = (int) gridPos.x;
            int y = (int) gridPos.y;

            if (model != null && model.getMap() != null) {
                model.getMap().addRoadByCoordinates(x, y);
                System.out.println("Built road at: " + x + ", " + y);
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
