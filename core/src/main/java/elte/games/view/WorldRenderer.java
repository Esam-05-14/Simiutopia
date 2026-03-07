package elte.games.view;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import elte.games.model.core.GameModel;

public class WorldRenderer {
    private SpriteBatch batch;
    private OrthographicCamera camera;

    public WorldRenderer() {
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
    }

    public void render(GameModel model, float delta) {
        camera.update();
        batch.setProjectionMatrix(camera.combined);

        batch.begin();
        // TODO: Loop through map tiles and call gridToIso() to draw them
        // TODO: Call renderVehicle() and renderRoute()
        batch.end();
    }

    public void resize(int width, int height) {
        camera.setToOrtho(false, width, height);
        camera.update();
    }

    // Mathematical magic: Converts flat grid (x, y) to diamond screen pixels
    public Vector2 gridToIso(float gridX, float gridY) {
        float screenX = (gridX - gridY) * 32f; // Assuming 64px tile width
        float screenY = (gridX + gridY) * 16f; // Assuming 32px tile height
        return new Vector2(screenX, screenY);
    }

    // Mathematical magic: Converts mouse clicks back to grid cells
    public Vector2 isoToGrid(float screenX, float screenY) {
        // TODO: Inverse math for mouse picking
        return new Vector2(0, 0);
    }

    public SpriteBatch getBatch() {
        return batch;
    }

    public void dispose() {
        batch.dispose();
    }
}
