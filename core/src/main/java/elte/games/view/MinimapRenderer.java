package elte.games.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import elte.games.model.core.GameModel;
import elte.games.model.core.Transport.Vehicle;
import elte.games.model.core.map.ForestTile;
import elte.games.model.core.map.RoadTile;
import elte.games.model.core.map.Tile;
import elte.games.model.core.map.WaterTile;

public class MinimapRenderer {
    private final ShapeRenderer shapeRenderer;

    private final float TILE_SIZE = 5f;
    private final float PADDING_X = 20f;
    private final float PADDING_Y = 20f;

    public MinimapRenderer() {
        this.shapeRenderer = new ShapeRenderer();
    }

    public void render(GameModel model, WorldRenderer worldRenderer) {
        elte.games.model.core.map.Map map = model.getMap();
        if (map == null || map.getTiles() == null) return;

        int width = map.getWidth();
        int height = map.getHeight();

        shapeRenderer.getProjectionMatrix().setToOrtho2D(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        shapeRenderer.setColor(new Color(0, 0, 0, 0.6f));
        shapeRenderer.rect(PADDING_X - 4, PADDING_Y - 4, (width * TILE_SIZE) + 8, (height * TILE_SIZE) + 8);

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Tile tile = map.getTile(x, y);
                if (tile == null) continue;

                if (tile instanceof WaterTile) {
                    shapeRenderer.setColor(Color.valueOf("#3b7dd8"));
                } else if (tile instanceof ForestTile) {
                    shapeRenderer.setColor(Color.valueOf("#1e5928"));
                } else if (tile instanceof RoadTile) {
                    shapeRenderer.setColor(Color.valueOf("#eeeeee"));
                } else {
                    shapeRenderer.setColor(Color.valueOf("#4ca34f"));
                }

                float drawX = PADDING_X + (x * TILE_SIZE);
                float drawY = PADDING_Y + ((height - 1 - y) * TILE_SIZE);
                shapeRenderer.rect(drawX, drawY, TILE_SIZE, TILE_SIZE);
            }
        }

        if (model.getVehicles() != null) {
            shapeRenderer.setColor(Color.RED);
            for (Vehicle v : model.getVehicles()) {
                float vx = PADDING_X + (v.currentX * TILE_SIZE);
                float vy = PADDING_Y + ((height - 1 - v.currentY) * TILE_SIZE);
                shapeRenderer.rect(vx, vy, TILE_SIZE, TILE_SIZE);
            }
        }
        shapeRenderer.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.WHITE);

        Vector2 camGrid = worldRenderer.isoToGrid(Gdx.graphics.getWidth() / 2f, Gdx.graphics.getHeight() / 2f);

        float viewWidth = (Gdx.graphics.getWidth() / 128f) * worldRenderer.getCamera().zoom * TILE_SIZE;
        float viewHeight = (Gdx.graphics.getHeight() / 64f) * worldRenderer.getCamera().zoom * TILE_SIZE;

        float boxX = PADDING_X + (camGrid.x * TILE_SIZE) - (viewWidth / 2f);
        float boxY = PADDING_Y + ((height - 1 - camGrid.y) * TILE_SIZE) - (viewHeight / 2f);

        shapeRenderer.rect(boxX, boxY, viewWidth, viewHeight);
        shapeRenderer.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    public void dispose() {
        shapeRenderer.dispose();
    }
}
