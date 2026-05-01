package elte.games.persistance;

import java.util.HashMap;
import java.util.Map;

public class SavedStop {
    public int id;
    public int gridX, gridY;
    public String displayName;
    public String nearbyTargetName;

    public int waitingPassengers;
    // We save Enum names as Strings to prevent JSON parsing crashes!
    public Map<String, Integer> waitingCargo = new HashMap<>();
}
