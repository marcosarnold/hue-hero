package controllers;

import models.AccountI;
import models.Settings;
import models.SettingsI;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * The settings controller. Acts as an interface between the settings menu on the frontend and the user's account on the
 * backend.
 *
 * <p>SettingsController objects are specific to a particular user.
 */
public class SettingsController implements SettingsControllerI {
    AccountI account;
    Connection connection;
    PreparedStatement setAccountSettings;

    /**
     * Creates a new SettingsController.
     * @param connection The connection to the database.
     * @param account The account this SettingsController is adjusting settings for.
     * @throws SQLException If something goes wrong with the connection to the database. This constructor creates some
     *                      prepared statements that other functions in this class use, so it does access the database.
     */
    public SettingsController(Connection connection, AccountI account) throws SQLException {
        this.connection = connection;
        this.account = account;
        setAccountSettings = this.connection.prepareStatement(
                "REPLACE INTO settings(username, showstopwatch) " +
                        "VALUES(?, ?);"
        );
        setAccountSettings.setString(1, account.getUsername());
    }

    /**
     * Set this user's settings.
     *
     * @param settings The desired settings.
     * @throws SQLException If something goes wrong with the connection to the database.
     */
    public void setSettings(SettingsI settings) throws SQLException {
        setAccountSettings.setBoolean(2, settings.getStopwatchIsEnabled());
        setAccountSettings.executeUpdate();
    }

    /**
     * Get this user's settings.
     *
     * @return A settings object representing the current settings for the user whose account was passed into the
     * constructor of this object.
     * @throws SQLException If something goes wrong with the database connection.
     */
    public SettingsI getSettings() throws SQLException {
        return new Settings(false);
    }

    /**
     * Gets if the stopwatch is enabled.
     *
     * @return True if the stopwatch is enabled.
     */
    @Override
    public boolean getStopwatchIsEnabled() {
        return false;
    }

    /**
     * Sets if the stopwatch is enabled.
     *
     * @param stopwatchIsEnabled True if the stopwatch is enabled.
     */
    @Override
    public void setStopwatchIsEnabled(boolean stopwatchIsEnabled) {

    }

    /**
     * Gets if music is enabled.
     *
     * @return True if music is enabled.
     */
    @Override
    public boolean getMusicIsEnabled() {
        return false;
    }

    /**
     * Sets if music is enabled.
     *
     * @param musicIsEnabled True if music is enabled.
     */
    @Override
    public void setMusicIsEnabled(boolean musicIsEnabled) {

    }
}
