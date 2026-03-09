package elte.games.model.core;

import java.util.List;
import java.util.ArrayList;

public class Persistence {

    private String saveDir;

    public Persistence(String saveDir) {
        this.saveDir = saveDir;
    }

    public boolean saveGame(GameModel model, String name) {
        // TODO: save the game model to storage
        return false;
    }

    public GameModel loadGame(String name) {
        // TODO: load the game model from storage
        return null;
    }

    public List<String> listSaves() {
        // TODO: return list of available save names
        return new ArrayList<>();
    }

    public void deleteSave(String name) {
        // TODO: delete a save file
    }

    public void autoSave() {
        // TODO: automatically save the current game
    }

    public String getSaveDir() {
        return saveDir;
    }

    public void setSaveDir(String saveDir) {
        this.saveDir = saveDir;
    }
}

