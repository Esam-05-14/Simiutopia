package elte.games.view;

import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.OrthographicCamera;

public class InputHandler implements InputProcessor {

    private OrthographicCamera camera;
    private int lastMouseX;
    private int lastMouseY;

    public InputHandler(OrthographicCamera camera) {
        this.camera = camera;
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
        // Record where the mouse was when the player first clicked
        lastMouseX = screenX;
        lastMouseY = screenY;

        return true;
    }

    @Override
    public boolean touchUp(int i, int i1, int i2, int i3) {
        return false;
    }

    @Override
    public boolean touchCancelled(int i, int i1, int i2, int i3) {
        return false;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        float deltaX = lastMouseX - screenX;
        float deltaY = screenY - lastMouseY ;

        // Move the camera by that amount, scaled by the current zoom level
        camera.translate(deltaX * camera.zoom, deltaY * camera.zoom);
        camera.update();

        //update the last mouse postion for the next frame
        lastMouseX = screenX;
        lastMouseY = screenY;

        return true;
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
