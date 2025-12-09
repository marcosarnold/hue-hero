package models;

import java.awt.Color;

public interface CellI {
    /**
     * @return none
     */
    void fill();

    /**
     * @return the color currently set
     */
    Color getColor();

    /**
     * @return number of a square to be colored
     */
    int getNumber();

    /**
     * @param number of the cell
     * @param color of the cell
     * @return whether the square has been filled or not
     */
    boolean getFill(int number, Color color);
}