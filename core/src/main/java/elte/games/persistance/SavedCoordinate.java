package elte.games.persistance;

public class SavedCoordinate {
    public int x, y;
    public SavedCoordinate() {} // Empty constructor required for LibGDX JSON!
    public SavedCoordinate(int x, int y) { this.x = x; this.y = y; }
}
