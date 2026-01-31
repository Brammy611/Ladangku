/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author ROG STRIX
 */
public abstract class Plant implements Storable { // Implements Storable
    protected String type; // Made protected for subclasses to set
    protected int growthScore;
    protected int maxGrowth; // Made protected for subclasses to set

    // Constructor to be called by subclasses
    public Plant(String type, int maxGrowth) {
        this.type = type;
        this.maxGrowth = maxGrowth;
        this.growthScore = 0;
    }

    public void water() {
        if (growthScore < maxGrowth) {
            growthScore += 1;
        }
    }

    public void fertilize() {
        if (growthScore < maxGrowth) {
            growthScore += 2;
            if (growthScore > maxGrowth) { // Cap at maxGrowth
                growthScore = maxGrowth;
            }
        }
    }

    public boolean isReadyToHarvest() {
        return growthScore >= maxGrowth;
    }

    public String getType() {
        return type;
    }

    public String getStatus() {
        if (isEmpty()) return "[No Plant]"; // Should not happen if plant object exists
        return isReadyToHarvest() ? "Ready to Harvest" : "Growing (" + growthScore + "/" + maxGrowth + ")";
    }

    // Method from Storable interface
    @Override
    public String getStorageKey() {
        return type;
    }

    // Helper to check if effectively empty (though an instance exists)
    // This is more of a conceptual check, as an instantiated Plant is not "empty"
    private boolean isEmpty() {
        return this.type == null || this.type.isEmpty();
    }
}