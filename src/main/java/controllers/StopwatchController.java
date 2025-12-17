package controllers;

import models.AccountI;
import models.TemplateI;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.Instant;

/**
 * The stopwatch controller. Acts as an interface between the stopwatch component of the template view on the frontend
 * and the user data on the backend, as well as doing some math to keep track of when the stopwatch should stop and
 * start.
 *
 * <p>StopwatchControllers are specific to a particular user and a particular template that that user is working on.
 */
public class StopwatchController implements StopwatchControllerI {
    private int cumulativeSecondsOnStopwatch;
    private int cumulativeSecondsSinceUserWasActive;
    private long timeOfLastStopwatchUpdate;
    private boolean userIsInactive;
    private final PreparedStatement setStopwatch;
    private final PreparedStatement markComplete;
    private final String templateName;
    private final String username;

    /**
     * Creates a new StopwatchController.
     * @param connection The connection to the database.
     * @param account The user account this stopwatch is associated with.
     * @param template The template this stopwatch is associated with.
     * @throws SQLException If something goes wrong with the connection to the database. This method creates some
     *                      prepared statements that other methods in this class use, so that's why it accesses the
     *                      database.
     */
    public StopwatchController(Connection connection, AccountI account, TemplateI template) throws SQLException {
        this.cumulativeSecondsOnStopwatch = 0;
        this.timeOfLastStopwatchUpdate = Instant.now().getEpochSecond();
        // TODO remove all connection stuff from this class, it doesn't need it
        this.setStopwatch = connection.prepareStatement(
                "REPLACE INTO usertemplate(username, tname, stopwatch) " +
                        "VALUES(?, ?, ?);"
        );

        this.markComplete = connection.prepareStatement(
                "UPDATE usertemplate " +
                        "SET inprogress = 0 " +
                        "WHERE tname = ? " +
                        "AND username = ?;"
        );

        setStopwatch.setString(2, template.getName());
        setStopwatch.setString(1, account.getUsername());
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

        boolean userWasInactive = false;

        if (userIsInactive && userActivity) {
            userWasInactive = true;
            this.userIsInactive = false;
        }

        if (userActivity) {
            this.cumulativeSecondsSinceUserWasActive = 0;
        }

        if (!userActivity) {
            this.cumulativeSecondsSinceUserWasActive += (int)(Instant.now().getEpochSecond()
                    - this.timeOfLastStopwatchUpdate);
            if (cumulativeSecondsSinceUserWasActive >= 60) {
                this.userIsInactive = true;
            }
        }

        if (!userWasInactive) {
            cumulativeSecondsOnStopwatch += (int) (Instant.now().getEpochSecond() - this.timeOfLastStopwatchUpdate);
        }
        this.timeOfLastStopwatchUpdate = Instant.now().getEpochSecond();
        return cumulativeSecondsOnStopwatch;
    }

    /**
     * Sets if the user is inactive now. Used to pause the stopwatch if the user has clicked away from the window.
     *
    * @param userIsInactive True if the user is inactive now.
     */
    @Override
    public void setUserIsInactive(boolean userIsInactive) {
        this.userIsInactive = userIsInactive;
    }
}
