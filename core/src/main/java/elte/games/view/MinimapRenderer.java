package elte.games.view;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;

import java.awt.*;

public class MinimapRenderer {
    public FrameBuffer fbo;
    public float scale;
    public Rectangle viewportRect;

    public MinimapRenderer() {
        // TODO: Initialize FBO bounds and scale
    }

    public void updateMapTexture() {
        // TODO: Draw the static map into the FBO. Only call this when a tile changes (e.g., a road is built).
    }

    public void renderMinimap(SpriteBatch batch) {
        // TODO: Draw the FBO texture to the corner of the screen
        // TODO: Draw little colored dots representing vehicles
    }

    public void handleClick(float screenX, float screenY) {
        // TODO: If player clicks the minimap, jump the main camera to that location
    }

    public void dispose() {
        if (fbo != null) fbo.dispose();
    }
}
