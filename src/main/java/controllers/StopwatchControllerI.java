package controllers;

import java.sql.SQLException;

/**
 * The stopwatch controller. Acts as an interface between the stopwatch component of the template view on the frontend
 * and the user data on the backend, as well as doing some math to keep track of when the stopwatch should stop and
 * start.
 *
 * <p>StopwatchControllers are specific to a particular user and a particular template that that user is working on.
 */
public interface StopwatchControllerI {
    /**
     * Gets the current time on the stopwatch.
     * @param userActivity Whether the user has been active since the last tick. This is used to determine how long it's
     *                     been since the user was active so we can pause the stopwatch after 1 minute of inactivity, so
     *                     it's very important that it is set accurately.
     * @return The current time on the stopwatch.
     */
    int getCurrentTime(boolean userActivity);

    /**
     * Sets if the user is inactive now. Used to pause the stopwatch if the user has clicked away from the window.
     * @param userIsInactive True if the user is inactive now.
     */
    void setUserIsInactive(boolean userIsInactive);

    /**
     * Closes the stopwatch when the user exits the program or the template. Flushes the current stopwatch time to the
     * database, so it's very important that this is called every time the stopwatch is closed.
     * @throws SQLException If something goes wrong with the connection to the database.
     */
    void closeStopwatch() throws SQLException;
}
