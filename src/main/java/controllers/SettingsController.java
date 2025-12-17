package controllers;

import models.AccountI;
import models.Settings;
import models.SettingsI;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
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
    PreparedStatement getAccountSettings;
    PreparedStatement initializeAccountSettings;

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
                "REPLACE INTO settings(username, showstopwatch, musicenabled) " +
                        "VALUES(?, ?, ?);"
        );
        setAccountSettings.setString(1, account.getUsername());

        getAccountSettings = this.connection.prepareStatement(
                "SELECT showstopwatch,musicenabled " +
                        "FROM settings " +
                        "WHERE username = ?;"
        );
        getAccountSettings.setString(1, account.getUsername());

        initializeAccountSettings = connection.prepareStatement(
                "INSERT IGNORE INTO settings(username,showstopwatch,musicenabled) " +
                        "VALUES(?, ?, ?);"
        );
        initializeAccountSettings.setString(1, account.getUsername());
        initializeAccountSettings.setBoolean(2, false);
        initializeAccountSettings.setBoolean(3, false);
        initializeAccountSettings.executeUpdate();
    }

    /**
     * Gets if the stopwatch is enabled.
     *
     * @return True if the stopwatch is enabled.
     * @throws SQLException If something goes wrong with the connection to the database.
     */
    @Override
    public boolean getStopwatchIsEnabled() throws SQLException {
        ResultSet result = getAccountSettings.executeQuery();
        result.next();
        return result.getBoolean("showstopwatch");
    }

    /**
     * Sets this user's settings.
     *
     * @param stopwatchIsEnabled True if the stopwatch is enabled.
     * @param musicIsEnabled     True if music is enabled.
     * @throws SQLException If something goes wrong with the connection to the database.
     */
    @Override
    public void setSettings(boolean stopwatchIsEnabled, boolean musicIsEnabled) throws SQLException {
        setAccountSettings.setBoolean(2, stopwatchIsEnabled);
        setAccountSettings.setBoolean(3, musicIsEnabled);
        setAccountSettings.executeUpdate();
    }

    /**
     * Gets if music is enabled.
     *
     * @return True if music is enabled.
     * @throws SQLException If something goes wrong with the connection to the database.
     */
    @Override
    public boolean getMusicIsEnabled() throws SQLException {
        ResultSet result = getAccountSettings.executeQuery();
        result.next();
        return result.getBoolean("musicenabled");
    }
}
