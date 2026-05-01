package elte.games.persistance;

import java.util.ArrayList;
import java.util.List;

public class SavedRoute {
    public String name;
    public int currentIndex;
    public boolean isCircular;
    // CRITICAL: We only save the IDs of the stops, NOT the stop objects!
    public List<Integer> scheduleStopIds = new ArrayList<>();
}
