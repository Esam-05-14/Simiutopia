package elte.games.model.core.map;

import elte.games.model.core.enums.FacilityType;
import elte.games.model.core.enums.CargoType;
import java.util.List;

public class Facility extends Zone {
    private FacilityType type;
    private CargoType outputCargo;
    private List<CargoType> inputStorage;
    private List<CargoType> currentOutput;
    private int maxStorage;
    private float productionRate;

    public Facility(int id, String name, List<Tile> occupiedTiles, FacilityType type, CargoType outputCargo, int maxStorage, float productionRate) {
        super(id, name, occupiedTiles);
        this.type = type;
        this.outputCargo = outputCargo;
        this.maxStorage = maxStorage;
        this.productionRate = productionRate;
        this.inputStorage = new java.util.ArrayList<>();
        this.currentOutput = new java.util.ArrayList<>();
    }

    @Override public void update(float delta) { }
    public void takeCargo(int amount) { }
    public void deliverCargo(int amount) { }
    public void produce() { }


    public FacilityType getType() { return type; }
    public void setType(FacilityType type) { this.type = type; }
    public CargoType getOutputCargo() { return outputCargo; }
    public void setOutputCargo(CargoType outputCargo) { this.outputCargo = outputCargo; }
    public List<CargoType> getInputStorage() { return inputStorage; }
    public void setInputStorage(List<CargoType> inputStorage) { this.inputStorage = inputStorage; }
    public List<CargoType> getCurrentOutput() { return currentOutput; }
    public void setCurrentOutput(List<CargoType> currentOutput) { this.currentOutput = currentOutput; }
    public int getMaxStorage() { return maxStorage; }
    public void setMaxStorage(int maxStorage) { this.maxStorage = maxStorage; }
    public float getProductionRate() { return productionRate; }
    public void setProductionRate(float productionRate) { this.productionRate = productionRate; }
}
