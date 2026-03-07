package elte.games.view;

import com.badlogic.gdx.scenes.scene2d.Stage;

public class GameHUD {
    private Stage stage;

    public GameHUD() {
        this.stage = new Stage();
        // TODO: Initialize fonts, money labels, and build menus
    }

    public void render() {
        stage.act();
        stage.draw();
    }

    public void update(long currentBalance, String currentDate) {
        // TODO: Update the text labels on the screen
    }

    public void showBankruptcy() {
        // TODO: Pop up a "Game Over" dialog
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public void dispose() {
        stage.dispose();
    }
}
