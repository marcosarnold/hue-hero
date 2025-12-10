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
}
