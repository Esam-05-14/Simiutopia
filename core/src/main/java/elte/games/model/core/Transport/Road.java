package elte.games.model.core.Transport;

import elte.games.model.core.enums.Direction;

public class Road {
    private boolean connectsNorth, connectsSouth, connectsEast, connectsWest;
    private Vehicle fwdOccupant;
    private Vehicle bwdOccupant;
    public Road(){}
    public boolean canDrive(Direction dir) {
        return true; //change later
    }

    public void enter(Vehicle v, Direction dir) { }
    public void leave(Vehicle v, Direction dir) { }
}
