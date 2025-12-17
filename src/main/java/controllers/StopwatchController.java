package controllers;

import models.AccountI;
import models.TemplateI;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.Instant;

public class StopwatchController implements StopwatchControllerI {
    private int cumulativeSecondsOnStopwatch;
    private int cumulativeSecondsSinceUserWasActive;
    private long timeOfLastStopwatchUpdate;
    private boolean userIsInactive;
    private final PreparedStatement setStopwatch;
    private final PreparedStatement markComplete;
    private final String templateName;
    private final String username;

    public StopwatchController(Connection connection, AccountI account, TemplateI template) throws SQLException {
        this.cumulativeSecondsOnStopwatch = 0;
        this.timeOfLastStopwatchUpdate = Instant.now().getEpochSecond();
        this.templateName = template.getName();
        this.username = account.getUsername();

        this.setStopwatch = connection.prepareStatement(
                "UPDATE usertemplate " +
                        "SET stopwatch = ? " +
                        "WHERE tname = ? " +
                        "AND username = ?;"
        );

        this.markComplete = connection.prepareStatement(
                "UPDATE usertemplate " +
                        "SET inprogress = 0 " +
                        "WHERE tname = ? " +
                        "AND username = ?;"
        );

        setStopwatch.setString(2, template.getName());
        setStopwatch.setString(3, account.getUsername());
    }

    /**
     * Gets the current time on the stopwatch.
     *
     * @param userActivity Whether the user has been active since the last tick. This is used to determine how long it's
     *                     been since the user was active so we can pause the stopwatch after 1 minute of inactivity, so
     *                     it's very important that it is set accurately.
     * @return The current time on the stopwatch.
     */
    @Override
    public int getCurrentTime(boolean userActivity) {
        if (userIsInactive && !userActivity) {
            this.timeOfLastStopwatchUpdate = Instant.now().getEpochSecond();
            return cumulativeSecondsOnStopwatch;
        }

        if (userActivity) {
            this.userIsInactive = false;
        } else {
            this.cumulativeSecondsSinceUserWasActive += (int)(Instant.now().getEpochSecond()
                    - this.timeOfLastStopwatchUpdate);
            if (cumulativeSecondsSinceUserWasActive >= 60) {
                this.userIsInactive = true;
            }
        }

        cumulativeSecondsOnStopwatch += (int)(Instant.now().getEpochSecond() - this.timeOfLastStopwatchUpdate);
        this.timeOfLastStopwatchUpdate = Instant.now().getEpochSecond();
        return cumulativeSecondsOnStopwatch;
    }

    /**
     * Sets if the user is inactive now. Used to pause the stopwatch if the user has clicked away from the window.
     *
     * @param userIsInactive
     */
    @Override
    public void setUserIsInactive(boolean userIsInactive) {
        this.userIsInactive = userIsInactive;
    }

    /**
     * Closes the stopwatch when the user exits the program or the template. Flushes the current stopwatch time to the
     * database, so it's very important that this is called every time the stopwatch is closed.
     */
    @Override
    public void closeStopwatch() throws SQLException {
        this.userIsInactive = true;
        setStopwatch.setInt(1, cumulativeSecondsOnStopwatch);
        setStopwatch.executeUpdate();
    }

    /**
     * Marks the template as complete in the database.
     * Should be called when the user finishes the puzzle.
     */
    public void markTemplateComplete() throws SQLException {
        markComplete.setString(1, templateName);
        markComplete.setString(2, username);
        markComplete.executeUpdate();
    }
}
