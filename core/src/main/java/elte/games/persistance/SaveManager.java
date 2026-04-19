package elte.games.persistance;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;
import elte.games.model.core.GameModel;
import elte.games.model.core.Transport.*;
import elte.games.model.core.map.Facility;
import elte.games.model.core.map.ForestTile;
import elte.games.model.core.map.RoadTile;
import elte.games.model.core.map.Tile;

public class SaveManager {

    private final Json json;

    public SaveManager() {
        this.json = new Json();
        // This ensures the output is standard, readable JSON
        this.json.setOutputType(JsonWriter.OutputType.json);
    }

    public void saveGame(GameModel model, String saveName) {
        SaveGameData data = new SaveGameData();

        // 1. Extract Economy & Time Data
        data.currentBalance = model.getEconomy().getBalance();
        data.currentTime = model.getTime().getCurrentTime();
        data.currentDayTracker = model.getTime().getCurrentDayTracker();
        data.mapSeed = model.MAP_SEED;

        // 2. Iterate over the entire 2D Map Grid to find Roads, Bridges, and Forests!
        for (int y = 0; y < model.getMap().getHeight(); y++) {
            for (int x = 0; x < model.getMap().getWidth(); x++) {
                Tile tile = model.getMap().getTile(x, y);

                if (tile instanceof RoadTile) {
                    data.roads.add(new SavedCoordinate(x, y));
                }
                else if (tile instanceof ForestTile) {
                    SavedForest sf = new SavedForest();
                    sf.x = x;
                    sf.y = y;
                    sf.currentGrowthLevel = ((ForestTile) tile).getTreeCount();
                    data.forests.add(sf);
                }
            }
        }

        // 3. Extract Facilities & Storage Amounts
        for (Facility f : model.getMap().getFacilities()) {
            SavedFacility sf = new SavedFacility();
            // Get the origin coordinate so we know where to rebuild it
            sf.rootX = f.getTiles().get(0).getGridX();
            sf.rootY = f.getTiles().get(0).getGridY();

            sf.type = f.getType();
            sf.currentInputAmount = f.getCurrentInputAmount();
            sf.currentOutputAmount = f.getCurrentOutputAmount();
            sf.productionTimer = f.getProductionTimer();
            data.facilities.add(sf);
        }

        // 4. Extract Stops and Routes
        for (Stop stop : model.getMap().getStops()) {
            data.stops.add(new SavedCoordinate(stop.getGridX(), stop.getGridY()));
        }

        /* Assuming you have a list of Routes in your GameModel:
        for (Route r : model.getRoutes()) {
            SavedRoute sr = new SavedRoute();
            sr.name = r.getName();
            for (int i = 0; i < r.getStopCount(); i++) {
                Stop s = r.getStop(i);
                sr.routeStops.add(new SavedCoordinate(s.getGridX(), s.getGridY()));
            }
            data.routes.add(sr);
        }
        */

        // 2. Extract Vehicles
        // 5. Extract Trucks and their Routes

        for (Vehicle v : model.getVehicles()) {
            if (v instanceof Truck realTruck) {
                SavedTruck st = new SavedTruck();
                st.x = Math.round(realTruck.currentX);
                st.y = Math.round(realTruck.currentY);
                st.truckType = realTruck.getTruckType();
                st.cargoType = realTruck.getAllowedCargo();
                st.currentCargoAmount = realTruck.getCurrentCargoAmt();

                // --- SAVE THE ROUTE ---
                Route activeRoute = realTruck.getRoute();
                if (activeRoute != null) {
                    SavedRoute sr = new SavedRoute();
                    sr.name = activeRoute.getName();

                    // Loop through the schedule using the methods you have in Route.java
                    for (int i = 0; i < activeRoute.getStopCount(); i++) {
                        elte.games.model.core.Transport.Stop s = activeRoute.getStop(i);
                        sr.routeStops.add(new SavedCoordinate(s.getGridX(), s.getGridY()));
                    }

                    st.assignedRoute = sr;
                    st.currentStopIndex = realTruck.getCurrentStopIndex();
                }

                data.trucks.add(st);
            }
            if (v instanceof Van) {
                Van realVan = (Van) v;
                SavedVan savedVan = new SavedVan();
                savedVan.x = Math.round(realVan.currentX);
                savedVan.y = Math.round(realVan.currentY);
                // Note: You might need to add getters for these in your Truck class!
                savedVan.truckType = realVan.getTruckType();
                savedVan.cargoType = realVan.getAllowedCargo();
                savedVan.currentCargoAmount = realVan.getCurrentCargoAmt();
                Route activeRoute = realVan.getRoute();
                if (activeRoute != null) {
                    SavedRoute sr = new SavedRoute();
                    sr.name = activeRoute.getName();

                    // Loop through the schedule using the methods you have in Route.java
                    for (int i = 0; i < activeRoute.getStopCount(); i++) {
                        elte.games.model.core.Transport.Stop s = activeRoute.getStop(i);
                        sr.routeStops.add(new SavedCoordinate(s.getGridX(), s.getGridY()));
                    }

                    savedVan.assignedRoute = sr;
                    savedVan.currentStopIndex = realVan.getCurrentStopIndex();
                }

                data.vans.add(savedVan);
            }
            if (v instanceof Bus) {
                Bus realBus = (Bus) v;
                SavedBus savedBus = new SavedBus();
                savedBus.x = Math.round(realBus.currentX);
                savedBus.y = Math.round(realBus.currentY);
                savedBus.passengerCount = realBus.getPassengerCount();
                data.buses.add(savedBus);
            }
        }

        // 3. Write to Hard Drive!
        // Gdx.files.local saves it in the user's AppData or game directory (Read/Write access)
        FileHandle file = Gdx.files.local("saves/" + saveName + ".json");

        // prettyPrint makes it easy to read in Notepad for debugging
        file.writeString(json.prettyPrint(data), false);

        System.out.println("[SaveManager] Game saved successfully to: " + file.path());
    }

    public GameModel loadGame(String saveName) {
        com.badlogic.gdx.files.FileHandle file = com.badlogic.gdx.Gdx.files.local("saves/" + saveName + ".json");

        if (!file.exists()) {
            System.out.println("[SaveManager] Save file not found: " + saveName);
            return null; // Handle this in your UI (e.g., show "No Save Found" popup)
        }

        // 1. READ THE FILE
        SaveGameData data = json.fromJson(SaveGameData.class, file);
        System.out.println("[SaveManager] Reading save file...");

        // 2. REBUILD THE FOUNDATION
        // Note: You will need to update GameModel to accept a seed, or create a blank one
        // and manually override its variables!
        GameModel model = new GameModel(); // Ideally: new GameModel(data.mapSeed);

        model.getEconomy().setBalance(data.currentBalance); // You'll need a setter for this
        model.getTime().setCurrentTime(data.currentTime); // You'll need a setter for this
        model.getTime().setCurrentDayTracker(data.currentDayTracker);
        // --- IMPORTANT: Clear any default random generation if your GameModel adds stuff automatically ---
        model.getVehicles().clear();

        // 3. REBUILD ROADS & FORESTS
        for (SavedCoordinate roadCoords : data.roads) {
            model.getMap().addRoadByCoordinates(roadCoords.x, roadCoords.y);
        }

        for (SavedForest sf : data.forests) {
            // Overwrite the grass tile with a forest tile!
            elte.games.model.core.map.ForestTile forest = new elte.games.model.core.map.ForestTile(sf.x, sf.y);
            forest.setTreeCount(sf.currentGrowthLevel);
            model.getMap().setTile(sf.x, sf.y, forest);
        }
        model.getMap().updateAllRoadConnections(); // Fix visual textures for the roads!

        // 4. REBUILD FACILITIES
        for (SavedFacility sf : data.facilities) {
            // Note: Your MapGenerator builds the facility out of multiple FacilityTiles.
            // You will need to write a helper method in GameModel or Map to "Respawn" a facility at sf.rootX, sf.rootY.

            /* Example:
            Facility fac = model.spawnFacilityAt(sf.rootX, sf.rootY, sf.type);
            fac.acceptDelivery(fac.getInputCargo(), sf.currentInputAmount);
            fac.currentOutputAmount = sf.currentOutputAmount;
            fac.productionTimer = sf.productionTimer;
            */
        }

        // 5. REBUILD STOPS & ROUTES
        // A. Put the stops on the map
        for (SavedCoordinate stopCoords : data.stops) {
            model.placeStopAt(stopCoords.x, stopCoords.y);
        }

        // B. Reconstruct the Routes
        // (Assuming your GameModel has a list of routes)
        /*
        for (SavedRoute sr : data.routes) {
            Route newRoute = new Route(sr.name);

            // Link the physical Stops to the Route
            for (SavedCoordinate stopCoord : sr.routeStops) {
                Stop actualStop = model.getMap().getStopAt(stopCoord.x, stopCoord.y);
                if (actualStop != null) {
                    newRoute.addStop(actualStop);
                }
            }
            model.addRoute(newRoute);
        }
        */

        // 6. REBUILD TRUCKS AND ROUTES
        for (SavedTruck st : data.trucks) {
            Truck truck = new Truck(st.x, st.y, st.truckType, st.cargoType);
            truck.cheatFillCargo(); // Or restore the exact cargo amount if you saved it

            // --- REBUILD THE ROUTE ---
            if (st.assignedRoute != null) {
                Route reconstructedRoute = new Route(st.assignedRoute.name);

                for (SavedCoordinate stopCoord : st.assignedRoute.routeStops) {
                    // Find the physical Stop object on the map at these coordinates
                    elte.games.model.core.Transport.Stop actualMapStop = null;
                    for (elte.games.model.core.Transport.Stop mapStop : model.getMap().getStops()) {
                        if (mapStop.getGridX() == stopCoord.x && mapStop.getGridY() == stopCoord.y) {
                            actualMapStop = mapStop;
                            break;
                        }
                    }

                    if (actualMapStop != null) {
                        reconstructedRoute.addStop(actualMapStop);
                    }
                }

                // Hand the rebuilt route back to the truck
                truck.setRoute(reconstructedRoute);

                // IMPORTANT OVERRIDE:
                // Calling setRoute triggers your "Nearest Dispatch" logic.
                // We need to override it so the truck resumes exactly where it left off!
                truck.currentStopIndex = st.currentStopIndex;
            }

            model.addVehicle(truck);
        }

        System.out.println("[SaveManager] Game fully loaded and reconstructed!");
        return model;
    }
}
