package models;

import java.awt.Color;

public interface CellI {
    /**
     * fills the cell with the color provided in the constructor when called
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
     * @return returns whether the cell has been filled
     */
    boolean isFilled();
}