/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author ROG STRIX
 */
public class Plot {
    private Plant plant; // A plot has a Plant (Aggregation)

    public boolean isEmpty() {
        return plant == null;
    }

    public void plant(Plant p) {
        if (isEmpty()) {
            this.plant = p;
        } else {
            System.out.println("Plot is not empty. Cannot plant.");
        }
    }

    public void water() {
        if (plant != null) {
            plant.water();
        } else {
            System.out.println("Cannot water, no plant in this plot.");
        }
    }

    public void fertilize() {
        if (plant != null) {
            plant.fertilize();
        } else {
            System.out.println("Cannot fertilize, no plant in this plot.");
        }
    }

    public boolean isReadyToHarvest() {
        return plant != null && plant.isReadyToHarvest();
    }

    // Harvest now returns a Storable type
    public Storable harvest() {
        if (isReadyToHarvest()) {
            Plant harvestedPlant = plant;
            plant = null; // Make the plot empty again
            return harvestedPlant; // Return the Plant object itself (which is Storable)
        }
        System.out.println("Cannot harvest, plant is not ready or plot is empty.");
        return null;
    }

    public String getStatus() {
        return isEmpty() ? "[Empty]" : "[" + plant.getType() + ": " + plant.getStatus() + "]";
    }

    // Optional: to get the plant itself if needed, without exposing internal state modification
    public Plant getPlant() {
        return plant;
    }
}
