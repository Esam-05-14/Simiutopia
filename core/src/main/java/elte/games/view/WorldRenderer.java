package elte.games.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import elte.games.model.core.GameModel;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.FileHandler;

public class WorldRenderer {
    private SpriteBatch batch;
    private OrthographicCamera camera;

    private Map<String, Texture> textures;

    // The pixel size of Kenney's isometric tiles.
    // If your tiles have gaps between them, you might need to tweak these numbers!
    private final float TILE_WIDTH = 128f;
    private final float TILE_HEIGHT = 64f;

    public WorldRenderer() {
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        textures = new HashMap<>();

        loadTextures();
    }

    private void loadTextures() {
        FileHandle dir = Gdx.files.internal("landscapes");

        if (dir.exists() && dir.isDirectory()) {
            for (FileHandle file : dir.list()) {
                // Only load PNG files to prevent crashes
                if (file.extension().equals("png")) {
                    // Strip the ".png" so the key is just the name (e.g., "grass")
                    textures.put(file.nameWithoutExtension(), new Texture(file));
                    System.out.println("Loaded texture: " + file.nameWithoutExtension());
                }
            }
        }else {
            System.err.println("Warning, no available assets");
        }


    }

    public void render(GameModel model, float delta) {
        camera.update();
        batch.setProjectionMatrix(camera.combined);

        batch.begin();
        // TODO: Loop through map tiles and call gridToIso() to draw them
        // TODO: Call renderVehicle() and renderRoute()
        Texture grass = textures.get("grass");
        if (grass != null){
            for (int x = 4 ; x >= 0 ; x--){
                for(int y = 4 ; y >= 0 ; y--){
                    Vector2 screenPos = gridToIso(x,y);
                    batch.draw(grass,screenPos.x, screenPos.y);
                }
            }
        }
        batch.end();
    }

    public void resize(int width, int height) {
        camera.setToOrtho(false, width, height);
        // Center the camera at coordinate (0,0) for now
        camera.position.set(50, 150, 0);
        camera.update();
    }

    // Mathematical magic: Converts flat grid (x, y) to diamond screen pixels
    public Vector2 gridToIso(float gridX, float gridY) {
        float screenX = (gridX - gridY) *  (TILE_WIDTH / 2f); // Assuming 64px tile width
        float screenY = (gridX + gridY) * (TILE_HEIGHT / 2f); // Assuming 32px tile height
        return new Vector2(screenX, screenY);
    }

    // Mathematical magic: Converts mouse clicks back to grid cells
    public Vector2 isoToGrid(float screenX, float screenY) {
        // TODO: Inverse math for mouse picking
        return new Vector2(0, 0);
    }
    public OrthographicCamera getCamera() {
        return camera;
    }

    public SpriteBatch getBatch() {
        return batch;
    }

    public void dispose() {
        batch.dispose();
        for (Texture tex : textures.values()) {
            tex.dispose();
        }
    }
}
