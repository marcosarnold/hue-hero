package controllers;

import models.AccountI;
import models.TemplateI;

import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TemplateController implements TemplateControllerI {
    private TemplateI template;
    private PreparedStatement setUserTemplateCell;
    private PreparedStatement getUserTemplateCell;
    private PreparedStatement insertUserTemplateCell;

    public TemplateController(Connection connection, TemplateI template, AccountI account) throws SQLException {
        this.template = template;
        setUserTemplateCell = connection.prepareStatement(
                "UPDATE usertemplatecell " +
                        "SET isfilled=? " +
                        "WHERE x=?" +
                        "AND y=?" +
                        "AND username=?" +
                        "AND tid = ?;"
        );
        setUserTemplateCell.setString(4, account.getUsername());
        setUserTemplateCell.setInt(5, template.getID());

        getUserTemplateCell = connection.prepareStatement(
                "SELECT isfilled " +
                        "FROM usertemplatecell " +
                        "WHERE x=? " +
                        "AND y=? " +
                        "AND username=? " +
                        "AND tid=?;"
        );
        getUserTemplateCell.setString(3, account.getUsername());
        getUserTemplateCell.setInt(4, template.getID());

        insertUserTemplateCell = connection.prepareStatement(
                "INSERT " +
                        "INTO usertemplatecell(x, y, username, tid, isfilled) " +
                        "VALUES (?, ?, ?, ?, ?);"
        );
        insertUserTemplateCell.setString(3, account.getUsername());
        insertUserTemplateCell.setInt(4, template.getID());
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
     * @return The score for this template.
     */
    @Override
    public int calculateScore(StopwatchControllerI stopwatchController) {
        int score = 0;
        for (int x = 0; x < this.template.getWidth(); x++) {
            for (int y = 0; y < this.template.getHeight(); y++) {
                // TODO don't know why this interface is defined like this, but it's weird and we should fix it
                if (template.getCell(x, y).getFill(template.getCell(x, y).getNumber(),
                        template.getCell(x, y).getColor())) {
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
     */
    @Override
    public void closeTemplate(StopwatchControllerI stopwatchController) throws SQLException {
        stopwatchController.closeStopwatch();

        for (int x = 0; x < this.template.getHeight(); x++) {
            for (int y = 0; y < this.template.getWidth(); y++) {
                this.getUserTemplateCell.setInt(1, x);
                this.getUserTemplateCell.setInt(2, y);
                ResultSet getUserTemplateCellResult = getUserTemplateCell.executeQuery();
                getUserTemplateCellResult.next();
                // There may be a way to do this without exceptions, which may be more efficient because unspooling the
                // stack takes a while and which would almost certainly be more readable, but this way should work.
                try {
                    getUserTemplateCellResult.getBoolean(1);
                } catch (SQLException e) {
                    if (e.getMessage().equals("Illegal operation on empty result set.")) {
                        this.insertUserTemplateCell.setInt(1, x);
                        this.insertUserTemplateCell.setInt(2, y);
                        this.insertUserTemplateCell.setBoolean(5,
                                this.template.getCell(x, y).getFill(
                                        this.template.getCell(x, y).getNumber(),
                                        this.template.getCell(x, y).getColor()
                                )
                        );
                        this.insertUserTemplateCell.executeUpdate();
                        continue;
                    } else {
                        throw e;
                    }
                }

                this.setUserTemplateCell.setBoolean(1, this.template.getCell(x, y).getFill(
                        this.template.getCell(x, y).getNumber(), this.template.getCell(x, y).getColor()));
                this.setUserTemplateCell.setInt(2, x);
                this.setUserTemplateCell.setInt(3, y);
                this.setUserTemplateCell.executeUpdate();
            }
        }
    }
}
