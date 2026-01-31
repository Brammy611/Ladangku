/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author ROG STRIX
 */
public class Field {
    private final Plot[][] plots; // Field is composed of Plots (Composition)

    public Field(int rows, int cols) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("Field dimensions must be positive.");
        }
        plots = new Plot[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                plots[i][j] = new Plot();
            }
        }
    }

    public Plot getPlot(int row, int col) {
        if (row >= 0 && row < plots.length && col >= 0 && col < plots[0].length) {
            return plots[row][col];
        }
        System.err.println("Accessing plot outside field boundaries: (" + row + "," + col + ")");
        return null; // Or throw an IndexOutOfBoundsException
    }

    public int getRows() {
        return plots.length;
    }

    public int getCols() {
        return plots.length > 0 ? plots[0].length : 0;
    }

    public String getStatus() {
        StringBuilder sb = new StringBuilder("Field Status:\n");
        for (int i = 0; i < getRows(); i++) {
            for (int j = 0; j < getCols(); j++) {
                Plot plot = getPlot(i,j); // Use getter for potential null safety
                if (plot != null) {
                    sb.append(plot.getStatus()).append(" ");
                } else {
                    sb.append("[Invalid Plot] ");
                }
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}
