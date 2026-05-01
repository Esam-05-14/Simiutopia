package elte.games.model.core.Transport;

import java.util.ArrayList;
import java.util.List;

public class Route {
    private List<Stop> schedule = new ArrayList<>();
    private int currentIndex;
    private boolean isCircular;
//    private Vehicle assignedVehicle;
    private String name;

    public Route(String name){
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public Stop getNextStop() {
        if (schedule.isEmpty()) return null;
        currentIndex = (currentIndex + 1) % schedule.size();
        return schedule.get(currentIndex);
    }

    public void addStop(Stop s) { schedule.add(s); }
    public void removeStop(Stop s) { schedule.remove(s); }
    public void reset() { currentIndex = 0; }
    public Stop getStop(int index) {
        if (schedule.isEmpty()) return null;
        return schedule.get(index % schedule.size()); // Loops back to start automatically!
    }

    public int getStopCount() {
        return schedule.size();
    }

    public int getCurrentIndex() {
        return currentIndex;
    }

    public boolean isCircular() {
        return isCircular;
    }
}

