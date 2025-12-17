package controllers;

import models.AccountI;
import models.TemplateI;

import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * The template controller. Acts as an interface between the template view on the frontend and the template and user
 * data on the backend.
 *
 * <p>TemplateControllers are specific to a particular user and a particular template that user is working on.
 */
public class TemplateController implements TemplateControllerI {
    private final TemplateI template;
    private final PreparedStatement setUserTemplateCell;
    private final PreparedStatement getUserTemplateCell;
    private final PreparedStatement insertUserTemplateCell;
    private final PreparedStatement replaceUserTemplate;

    /**
     * Creates a new TemplateController.
     * @param connection The connection to the database.
     * @param template The template this controller is for.
     * @param account The user this template fill is associated with.
     * @throws SQLException If something goes wrong with the connection to the database. This method prepares some
     *                      statements that other methods in this class use, so that's why it accesses the database.
     */
    public TemplateController(Connection connection, TemplateI template, AccountI account) throws SQLException {
        this.template = template;
        setUserTemplateCell = connection.prepareStatement(
                "UPDATE usertemplatecell " +
                        "SET isfilled=? " +
                        "WHERE x=?" +
                        "AND y=?" +
                        "AND username=?" +
                        "AND tname = ?;"
        );
        setUserTemplateCell.setString(4, account.getUsername());
        setUserTemplateCell.setString(5, template.getName());

        getUserTemplateCell = connection.prepareStatement(
                "SELECT isfilled " +
                        "FROM usertemplatecell " +
                        "WHERE x=? " +
                        "AND y=? " +
                        "AND username=? " +
                        "AND tname=?;"
        );
        getUserTemplateCell.setString(3, account.getUsername());
        getUserTemplateCell.setString(4, template.getName());

        insertUserTemplateCell = connection.prepareStatement(
                "REPLACE " +
                        "INTO usertemplatecell(x, y, username, tname, isfilled) " +
                        "VALUES (?, ?, ?, ?, ?);"
        );
        insertUserTemplateCell.setString(3, account.getUsername());
        insertUserTemplateCell.setString(4, template.getName());

        replaceUserTemplate = connection.prepareStatement(
                "REPLACE INTO usertemplate(username, tname, inprogress, stopwatch) " +
                        "VALUES(?, ?, ?, ?);"
        );
        replaceUserTemplate.setString(1, account.getUsername());
        replaceUserTemplate.setString(2, account.getUsername());
    }

    /**
     * Attempts to fill a cell with a color.
     *
     * @param x     The x coordinate of the cell on the grid.
     * @param y     The y coordinate of the cell on the grid.
     * @param color The color to try and fill with.
     * @return True if the color was correct and the cell was successfully filled, false if the color was incorrect and
     * the cell was not filled.
     */
    @Override
    public boolean fillCell(int x, int y, Color color) {
        if (this.template.getCell(x, y).getColor() == color) {
            this.template.getCell(x, y).fill();
            return true;
        } else {
            return false;
        }
    }

    /**
     * Calculate the score for this template in its current state.
     *
     * @param stopwatchController The stopwatch controller for this template
     * @param usedAutofill True if the user used the autofill function to fill this template.
     * @return The score for this template.
     */
    @Override
    public int calculateScore(StopwatchControllerI stopwatchController, boolean usedAutofill) {
        int score = 0;
        for (int x = 0; x < this.template.getWidth(); x++) {
            for (int y = 0; y < this.template.getHeight(); y++) {
                if (template.getCell(x, y).isFilled()) {
                    score += 100;
                }
            }
        }
        // TODO make time a factor
        return score;
    }

    /**
     * Close the template - call this when the user leaves so everything gets flushed to the database.
     *
     * <p>This method will call stopwatchController.closeStopwatch() for you.
     *
     * @param stopwatchController The stopwatch controller for the current template.
     * @param usedAutofill True if the user used the autofill function to fill this template.
     * @throws SQLException If something strange happens with the connection to the database.
     */
    @Override
    public void closeTemplate(StopwatchControllerI stopwatchController, boolean usedAutofill) throws SQLException {
        int stopwatch = stopwatchController.getCurrentTime(false);
        stopwatchController.setUserIsInactive(true);
        boolean inProgress = false;

        for (int x = 0; x < this.template.getWidth(); x++) {
            for (int y = 0; y < this.template.getHeight(); y++) {
                this.getUserTemplateCell.setInt(1, x);
                this.getUserTemplateCell.setInt(2, y);
                ResultSet getUserTemplateCellResult = getUserTemplateCell.executeQuery();
                getUserTemplateCellResult.next();
                // There may be a way to do this without exceptions, which may be more efficient because unspooling the
                // stack takes a while and which would almost certainly be more readable, but this way should work.
                // TODO since insertUserTemplateCell is actually a REPLACE statement now, we can get rid of the gross
                // TODO exception thing
                try {
                    getUserTemplateCellResult.getBoolean(1);
                } catch (SQLException e) {
                    if (e.getMessage().equals("Illegal operation on empty result set.")) {
                        this.insertUserTemplateCell.setInt(1, x);
                        this.insertUserTemplateCell.setInt(2, y);
                        this.insertUserTemplateCell.setBoolean(5, this.template.getCell(x, y).isFilled());
                        this.insertUserTemplateCell.executeUpdate();
                        continue;
                    } else {
                        throw e;
                    }
                }

                this.setUserTemplateCell.setBoolean(1, this.template.getCell(x, y).isFilled());
                this.setUserTemplateCell.setInt(2, x);
                this.setUserTemplateCell.setInt(3, y);
                this.setUserTemplateCell.executeUpdate();

                if (!this.template.getCell(x, y).isFilled()) {
                    inProgress = true;
                }
            }
        }

        replaceUserTemplate.setBoolean(3, inProgress);
        replaceUserTemplate.setInt(4, stopwatch);
        replaceUserTemplate.executeUpdate();
    }
}
