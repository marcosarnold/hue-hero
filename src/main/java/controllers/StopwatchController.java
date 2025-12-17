package controllers;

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

    /**
     * Creates a new StopwatchController.
     */
    public StopwatchController() {
        this.cumulativeSecondsOnStopwatch = 0;
        this.timeOfLastStopwatchUpdate = Instant.now().getEpochSecond();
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
