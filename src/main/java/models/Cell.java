package main.java.models;

import java.awt.Color;

public class Cell {
//    private final int x;
//    private final int y;
    private final int num;
    private final Color color;
    private boolean isFilled;

    /**
     * @param num the number associated with the color of the cell
     * @param color the color instance of the cell
     */
    public Cell(int num, Color color) {
        this.num = num;
        this.color = color;
    }

    /**
     * fills the cell with the color provided in the constructor when called
     */
    public void fill() {
        isFilled = true;
    }

    /**
     * @return the color of the cell assigned during initialization
     */
    public Color getColor() {
        return color;
    }

    /**
     * @return the number associated with the color of the cell assigned during initialization
     */
    public int getNumber() {
        return num;
    }

    /**
     * @return returns whether the cell has been filled
     */
    public boolean isFilled() {
        return isFilled;
    }
}