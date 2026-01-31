/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author ROG STRIX
 */

public class FarmGame {
    private final Field field;
    private final Storage storage;

    public FarmGame() {
        field = new Field(5, 5); // 3x3 grid
        storage = new Storage();
    }

    public boolean plantSeed(String type, int row, int col) {
        Plot plot = field.getPlot(row, col);
        if (plot == null || !plot.isEmpty()) { // Added null check for plot
            System.out.println("Plot is null or not empty at (" + row + "," + col + ")");
            return false;
        }

        Plant newPlant; // Polymorphic reference
        switch (type) {
            case "Wheat":
                newPlant = new Wheat();
                break;
            case "Corn":
                newPlant = new Corn();
                break;
            case "Tomato":
                newPlant = new Tomato();
                break;
            default:
                System.out.println("Unknown plant type: " + type + ". Cannot plant.");
                return false; // Or throw an IllegalArgumentException
        }

        plot.plant(newPlant); // Plant the specific subclass instance
        System.out.println("Planted " + type + " at (" + row + "," + col + ")");
        return true;
    }

    public void waterPlant(int row, int col) {
        Plot plot = field.getPlot(row, col);
        if (plot != null && !plot.isEmpty()) { // Added null check
            plot.water();
            System.out.println("Watered plant at (" + row + "," + col + ")");
        } else {
            System.out.println("No plant to water at this plot or plot does not exist.");
        }
    }

    public void fertilizePlant(int row, int col) {
        Plot plot = field.getPlot(row, col);
        if (plot != null && !plot.isEmpty()) { // Added null check
            plot.fertilize();
            System.out.println("Fertilized plant at (" + row + "," + col + ")");
        } else {
            System.out.println("No plant to fertilize at this plot or plot does not exist.");
        }
    }

    public void harvestPlant(int row, int col) {
        Plot plot = field.getPlot(row, col);
        if (plot != null && plot.isReadyToHarvest()) { // Added null check
            Storable harvestedItem = plot.harvest(); // Plant is Storable
            if (harvestedItem != null) {
                storage.addItem(harvestedItem); // Pass Storable object
                System.out.println("Harvested " + harvestedItem.getStorageKey() + " at (" + row + "," + col + ")");
            } else {
                 System.out.println("Harvest failed, item was null at (" + row + "," + col + ")");
            }
        } else {
            System.out.println("Plant is not ready to harvest or plot does not exist.");
        }
    }

    public String getStorageSummary() {
        return storage.getSummary();
    }

    public Field getField() {
        return field;
    }
}
