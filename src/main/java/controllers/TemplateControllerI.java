package controllers;

import java.awt.Color;
import java.sql.SQLException;

/**
 * The template controller. Acts as an interface between the template view on the frontend and the template and user
 * data on the backend.
 *
 * <p>TemplateControllers are specific to a particular user and a particular template that user is working on.
 */
public interface TemplateControllerI {
    /**
     * Attempts to fill a cell with a color.
     * @param x The x coordinate of the cell on the grid.
     * @param y The y coordinate of the cell on the grid.
     * @param color The color to try and fill with.
     * @return True if the color was correct and the cell was successfully filled, false if the color was incorrect and
     * the cell was not filled.
     */
    boolean fillCell(int x, int y, Color color);

    /**
     * Calculate the score for this template in its current state.
     * @return The score for this template.
     */
    int calculateScore(StopwatchControllerI stopwatchController);

    /**
     * Close the template - call this when the user leaves so everything gets flushed to the database.
     *
     * <p>This method will call stopwatchController.closeStopwatch() for you.
     * @param stopwatchController The stopwatch controller for the current template.
     */
    void closeTemplate(StopwatchControllerI stopwatchController) throws SQLException;
}
