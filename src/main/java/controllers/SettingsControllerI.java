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
     * @throws SQLException If something goes wrong with the connection to the database.
     */
    boolean getStopwatchIsEnabled() throws SQLException;

    /**
     * Sets this user's settings.
     * @param stopwatchIsEnabled True if the stopwatch is enabled.
     * @param musicIsEnabled True if music is enabled.
     * @throws SQLException If something goes wrong with the connection to the database.
     */
    void setSettings(boolean stopwatchIsEnabled, boolean musicIsEnabled) throws SQLException;

    /**
     * Gets if music is enabled.
     * @return True if music is enabled.
     * @throws SQLException If something goes wrong with the connection to the database.
     */
    boolean getMusicIsEnabled() throws SQLException;
}
