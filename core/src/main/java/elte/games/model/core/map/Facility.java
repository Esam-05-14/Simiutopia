package elte.games.model.core.map;

import elte.games.enums.FacilityType;
import elte.games.enums.CargoType;
import elte.games.util.DebugLog;

import java.util.List;

public class Facility extends Zone {
    private FacilityType type;

    private CargoType inputCargo;
    private CargoType outputCargo;


    private int currentInputAmount = 20;
    private int currentOutputAmount = 20;
    private int maxInputStorage;
    private int maxOutputStorage;

    private float productionRate;
    private float productionTimer = 0f;


    public Facility(int id, String name, List<Tile> occupiedTiles, FacilityType type, CargoType inputCargo,CargoType outputCargo, int maxInputStorage,int maxOutputStorage,  float productionRate) {
        super(id, name, occupiedTiles);
        this.type = type;
        this.outputCargo = outputCargo;
        this.inputCargo = inputCargo;
        this.maxInputStorage = maxInputStorage;
        this.maxOutputStorage = maxOutputStorage;
        this.productionRate = productionRate;
    }

    @Override public void update(float delta) {
        productionTimer += delta;
        if(productionTimer >= productionRate){
            produce();
        }
    }

    public void produce() {
        if(currentOutputAmount >= maxOutputStorage){
            return;
        }
        if(inputCargo != null){
            if(currentInputAmount <= 0){
                return;
            }
            currentInputAmount--;
        }
        currentOutputAmount++;
        productionTimer = 0f;
        DebugLog.debug(this.getName() + " produced 1 " + outputCargo.name());
    }
    /**
     * Called when a truck arrives to DROP OFF raw materials.
     * @return The actual amount accepted (in case the storage gets full halfway)
     */
    public int acceptDelivery(CargoType type, int amount) {
        if(this.inputCargo == null || this.inputCargo != type){
            return 0;
        }
        int availableSpace = maxInputStorage - currentInputAmount;
        int amountAccepted = Math.min(availableSpace, amount);
        currentInputAmount += amountAccepted;
        return amountAccepted;
    }
    public int provideCargo(CargoType type,int amount) {
        if(this.outputCargo != type){
            return 0;
        }
        int amountGiven = Math.min(amount, currentOutputAmount);
        currentOutputAmount -= amountGiven;
        return  amountGiven;
    }


    public FacilityType getType() { return type; }
    public void setType(FacilityType type) { this.type = type; }
    public CargoType getOutputCargo() { return outputCargo; }
    public CargoType getInputCargo() { return inputCargo; }
    public void setOutputCargo(CargoType outputCargo) { this.outputCargo = outputCargo; }

    public int getCurrentInputAmount() {
        return currentInputAmount;
    }

    public int getCurrentOutputAmount() {
        return currentOutputAmount;
    }

    public int getMaxInputStorage() {
        return maxInputStorage;
    }

    public int getMaxOutputStorage() {
        return maxOutputStorage;
    }

    public float getProductionTimer() {
        return productionTimer;
    }

    public float getProductionRate() { return productionRate; }
    public void setProductionRate(float productionRate) { this.productionRate = productionRate; }

    public void setCurrentInputAmount(int currentInputAmount) {
        this.currentInputAmount = currentInputAmount;
    }

    public void setCurrentOutputAmount(int currentOutputAmount) {
        this.currentOutputAmount = currentOutputAmount;
    }
}
