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
     * @param stopwatchController The stopwatch controller for this template
     * @param usedAutofill True if the user used the autofill function to fill this template.
     * @return The score for this template.
     */
    int calculateScore(StopwatchControllerI stopwatchController, boolean usedAutofill);

    /**
     * Close the template - call this when the user leaves so everything gets flushed to the database.
     *
     * <p>This method will call stopwatchController.closeStopwatch() for you.
     * @param stopwatchController The stopwatch controller for the current template.
     * @param usedAutofill True if the user used the autofill function to fill this template.
     * @throws SQLException If something strange happens with the connection to the database.
     */
    void closeTemplate(StopwatchControllerI stopwatchController, boolean usedAutofill) throws SQLException;
}
