package elte.games.model.core.Transport;

import java.util.List;

public class Stop {
    private java.util.Map<elte.games.model.core.enums.CargoType, Integer> waitingCargo;
    private int waitingPassengers;
    private List<Route> linkedRoutes;
    public Stop(){}
    public void loadCargo(Vehicle v) { /*stop to vehicle */ }
    public void unloadCargo(Vehicle v) { /*vehicle to stop */ }
    public int getWaiting() { return waitingPassengers; }
}
