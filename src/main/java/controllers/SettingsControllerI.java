package controllers;

import models.SettingsI;

import java.sql.SQLException;

/**
 * The settings controller. Acts as an interface between the settings menu on the frontend and the user's account on the
 * backend.
 *
 * <p>SettingsController objects are specific to a particular user.
 */
public interface SettingsControllerI {
    /**
     * Gets if the stopwatch is enabled.
     * @return True if the stopwatch is enabled.
     */
    boolean getStopwatchIsEnabled();

    /**
     * Sets if the stopwatch is enabled.
     * @param stopwatchIsEnabled True if the stopwatch is enabled.
     */
    void setStopwatchIsEnabled(boolean stopwatchIsEnabled);

    /**
     * Gets if music is enabled.
     * @return True if music is enabled.
     */
    boolean getMusicIsEnabled();

    /**
     * Sets if music is enabled.
     * @param musicIsEnabled True if music is enabled.
     */
    void setMusicIsEnabled(boolean musicIsEnabled);
}
