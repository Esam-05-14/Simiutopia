package elte.games.persistance;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;
import elte.games.model.core.Economy.Transaction;
import elte.games.model.core.GameModel;
import elte.games.model.core.Transport.*;
import elte.games.model.core.map.*;

import java.util.ArrayList;
import java.util.List;

public class SaveManager {

    private final Json json;

    public SaveManager() {
        this.json = new Json();
        this.json.setOutputType(JsonWriter.OutputType.json);
    }

    public void saveGame(GameModel model, String saveName) {
        SaveGameData data = new SaveGameData();

        // --- 1. ECONOMY & TIME ---
        data.currentBalance = model.getEconomy().getBalance();
        data.currentTime = model.getTime().getCurrentTime();
        data.currentDayTracker = model.getTime().getCurrentDayTracker();
        data.mapSeed = model.MAP_SEED; // Uncomment if your model exposes the seed!

        for (Transaction tx : model.getEconomy().getTxHistory()) {
            SavedTransaction stx = new SavedTransaction();
            stx.timestamp = tx.getTimestamp();
            stx.amount = tx.getAmount();
            stx.type = tx.getType();
            stx.description = tx.getDescription();
            data.txHistory.add(stx);
        }

        // --- 2. MAP GRID (Roads, Bridges, Forests) ---
        for (int y = 0; y < model.getMap().getHeight(); y++) {
            for (int x = 0; x < model.getMap().getWidth(); x++) {
                Tile tile = model.getMap().getTile(x, y);

                if (tile instanceof BridgeTile) {
                    BridgeTile bt = (BridgeTile) tile;
                    SavedBridge sb = new SavedBridge();
                    sb.x = x;
                    sb.y = y;
                    sb.bridgeType = bt.getBridgeType();
                    sb.isHorizontal = bt.isHorizontal();
                    data.bridges.add(sb);
                }
                else if (tile instanceof RoadTile) {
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

        // --- 3. ZONES (Facilities & Cities) ---
        for (Facility f : model.getMap().getFacilities()) {
            SavedFacility sf = new SavedFacility();
            sf.rootX = f.getTiles().get(0).getGridX();
            sf.rootY = f.getTiles().get(0).getGridY();
            sf.type = f.getType();
            sf.currentInputAmount = f.getCurrentInputAmount();
            sf.currentOutputAmount = f.getCurrentOutputAmount();
            sf.productionTimer = f.getProductionTimer();
            data.facilities.add(sf);
        }

        for (City c : model.getMap().getCities()) {
            SavedCity sc = new SavedCity();
            sc.rootX = c.getTiles().get(0).getGridX();
            sc.rootY = c.getTiles().get(0).getGridY();
            sc.population = c.getPopulation();
            sc.waitingPassengers = c.getWaitingPassengers();
            data.cities.add(sc);
        }

        // --- 4. LOGISTICS (Stops & Routes) ---
        for (Stop stop : model.getMap().getStops()) {
            SavedStop ss = new SavedStop();
            ss.id = stop.getId();
            ss.gridX = stop.getGridX();
            ss.gridY = stop.getGridY();
            ss.displayName = stop.getDisplayName();
            ss.waitingPassengers = stop.getWaitingPassengers();
            data.stops.add(ss);
        }

        for (Route r : model.getAllRoutes()) {
            SavedRoute sr = new SavedRoute();
            sr.name = r.getName();
            sr.currentIndex = r.getCurrentIndex(); // If you added this getter
            sr.isCircular = r.isCircular();        // If you added this getter

            for (int i = 0; i < r.getStopCount(); i++) {
                sr.scheduleStopIds.add(r.getStop(i).getId());
            }
            data.routes.add(sr);
        }

        // --- 5. VEHICLES ---
        for (Vehicle v : model.getVehicles()) {
            if (v instanceof Truck) {
                Truck realTruck = (Truck) v;
                SavedTruck st = new SavedTruck();
                st.x = Math.round(realTruck.currentX);
                st.y = Math.round(realTruck.currentY);
                st.truckType = realTruck.getTruckType();
                st.cargoType = realTruck.getAllowedCargo();
                st.currentCargoAmount = realTruck.getCurrentCargoAmt();
                st.vehicleLevel = realTruck.getVehicleLevel();

                if (realTruck.getRoute() != null) {
                    st.assignedRouteName = realTruck.getRoute().getName();
                    st.currentStopIndex = realTruck.getCurrentStopIndex();
                }
                data.trucks.add(st);
            }
            else if (v instanceof Van) {
                Van realVan = (Van) v;
                SavedVan sv = new SavedVan();
                sv.x = Math.round(realVan.currentX);
                sv.y = Math.round(realVan.currentY);
                sv.vanType = realVan.getVanType();
                sv.cargoType = realVan.getAllowedCargo();
                sv.currentCargoAmount = realVan.getCurrentCargoAmt();
                sv.vehicleLevel = realVan.getVehicleLevel();

                if (realVan.getRoute() != null) {
                    sv.assignedRouteName = realVan.getRoute().getName();
                    sv.currentStopIndex = realVan.getCurrentStopIndex();
                }
                data.vans.add(sv);
            }
            else if (v instanceof Bus) {
                Bus realBus = (Bus) v;
                SavedBus sb = new SavedBus();
                sb.x = Math.round(realBus.currentX);
                sb.y = Math.round(realBus.currentY);
                sb.passengerCount = realBus.getPassengerCount();
                sb.vehicleLevel = realBus.getVehicleLevel();

                if (realBus.getRoute() != null) {
                    sb.assignedRouteName = realBus.getRoute().getName();
                    sb.currentStopIndex = realBus.getCurrentStopIndex();
                }
                data.buses.add(sb);
            }
        }

        FileHandle file = Gdx.files.local("saves/" + saveName + ".json");
        file.writeString(json.prettyPrint(data), false);
        System.out.println("[SaveManager] Game saved successfully to: " + file.path());
    }

    public GameModel loadGame(String saveName) {
        FileHandle file = Gdx.files.local("saves/" + saveName + ".json");

        if (!file.exists()) {
            System.out.println("[SaveManager] Save file not found: " + saveName);
            return null;
        }

        SaveGameData data = json.fromJson(SaveGameData.class, file);
        System.out.println("[SaveManager] Reading save file...");

        // --- 1. REBUILD FOUNDATION ---
        GameModel model = new GameModel(); // Pass data.mapSeed here if your constructor supports it!

        // Economy
        model.getEconomy().setBalance(data.currentBalance); // Make sure you have this setter!

        List<Transaction> restoredTransactions = new ArrayList<>();
        for (SavedTransaction stx : data.txHistory) {
            Transaction tx = new Transaction(stx.timestamp, stx.amount, stx.type, stx.description);
            restoredTransactions.add(tx);
        }
        model.getEconomy().restoreTransactions(restoredTransactions);


        // Time
        model.getTime().setCurrentTime(data.currentTime);
        model.getTime().setCurrentDayTracker(data.currentDayTracker);

        // Clear default generation
        model.clearAllVehicles();
        model.clearAllRoutes();
        model.getMap().clearAllStops();

        // --- 2. REBUILD ROADS, BRIDGES, FORESTS ---
        for (SavedCoordinate roadCoords : data.roads) {
            model.getMap().addRoadByCoordinates(roadCoords.x, roadCoords.y);
        }
        for (SavedBridge sb : data.bridges) {
            model.getMap().setTile(sb.x, sb.y, new BridgeTile(sb.x, sb.y, sb.bridgeType, sb.isHorizontal));
        }
        for (SavedForest sf : data.forests) {
            ForestTile forest = new ForestTile(sf.x, sf.y);
            forest.setTreeCount(sf.currentGrowthLevel);
            model.getMap().setTile(sf.x, sf.y, forest);
        }
        model.getMap().updateAllRoadConnections();

        // --- 3. REBUILD FACILITIES & CITIES ---
        // Because the map generator already placed the physical tiles, we just find them and update the stats!
        for (SavedFacility sf : data.facilities) {
            Facility f = model.getMap().getFacilityAt(sf.rootX, sf.rootY);
            if (f != null) {
                f.setCurrentInputAmount(sf.currentInputAmount);
                f.setCurrentOutputAmount(sf.currentOutputAmount);
            }
        }
        for (SavedCity sc : data.cities) {
            City c = model.getMap().getCityAt(sc.rootX, sc.rootY);
            if (c != null) {
                c.setPopulation(sc.population);
                c.setWaitingPassengers(sc.waitingPassengers);
            }
        }

        // --- 4. REBUILD STOPS & ROUTES ---
        List<Stop> restoredStops = new ArrayList<>();
        for (SavedStop ss : data.stops) {
            restoredStops.add(new Stop(ss.id, ss.gridX, ss.gridY, ss.displayName, ss.nearbyTargetName));
        }
        model.getMap().setStops(restoredStops);

        for (SavedRoute sr : data.routes) {
            Route newRoute = new Route(sr.name);

            for (Integer stopId : sr.scheduleStopIds) {
                // Look through the map's stops to find the one with the matching ID
                for (Stop mapStop : model.getMap().getStops()) {
                    if (mapStop.getId() == stopId) {
                        newRoute.addStop(mapStop);
                        break;
                    }
                }
            }
            model.addRoute(newRoute);
        }

        // --- 5. REBUILD VEHICLES ---
        for (SavedTruck st : data.trucks) {
            Truck truck = new Truck(st.x, st.y, st.truckType, st.cargoType);
            truck.setCurrentCargo(st.currentCargoAmount);
            truck.setVehicleLevel(st.vehicleLevel);

            if (st.assignedRouteName != null) {
                for (Route r : model.getAllRoutes()) {
                    if (r.getName().equals(st.assignedRouteName)) {
                        truck.setRoute(r);
                        truck.currentStopIndex = st.currentStopIndex; // Override dispatch logic!
                        break;
                    }
                }
            }
            model.addVehicle(truck);
        }

        for (SavedVan sv : data.vans) {
            Van van = new Van(sv.x, sv.y, sv.vanType, sv.cargoType);
            van.setCurrentCargoAmt(sv.currentCargoAmount);
            van.setVehicleLevel(sv.vehicleLevel);

            if (sv.assignedRouteName != null) {
                for (Route r : model.getAllRoutes()) {
                    if (r.getName().equals(sv.assignedRouteName)) {
                        van.setRoute(r);
                        van.currentStopIndex = sv.currentStopIndex; // Override dispatch logic!
                        break;
                    }
                }
            }
            model.addVehicle(van);

        }

        // (Repeat the exact same logic for Vans and Buses here!)
        for (SavedBus sb : data.buses) {
            Bus bus = new Bus(sb.x, sb.y);
            bus.loadPassengers(sb.passengerCount);
            bus.setVehicleLevel(sb.vehicleLevel);

            if (sb.assignedRouteName != null) {
                for (Route r : model.getAllRoutes()) {
                    if (r.getName().equals(sb.assignedRouteName)) {
                        bus.setRoute(r);
                        bus.currentStopIndex = sb.currentStopIndex;
                        break;
                    }
                }
            }
            model.addVehicle(bus);
        }

        System.out.println("[SaveManager] Game fully loaded and reconstructed!");
        return model;
    }
}
