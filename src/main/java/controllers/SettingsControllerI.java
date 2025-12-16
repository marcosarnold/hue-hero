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
     * Set this user's settings.
     * @param settings The desired settings.
     */
    void setSettings(SettingsI settings) throws SQLException;

    /**
     * Get this user's settings.
     * @return A settings object representing the current settings for the user whose account was passed into the
     *         constructor of this object.
     * @throws SQLException If something goes wrong with the database connection.
     */
    SettingsI getSettings() throws SQLException;
}
