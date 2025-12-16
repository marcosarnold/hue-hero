package controllers;

import models.AccountI;
import models.Settings;
import models.SettingsI;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

// TODO javadoc & tests

public class SettingsController implements SettingsControllerI {
    AccountI account;
    Connection connection;
    PreparedStatement setAccountSettings;
    public SettingsController(Connection connection, AccountI account) throws SQLException {
        this.connection = connection;
        this.account = account;
        setAccountSettings = this.connection.prepareStatement(
                "UPDATE settings " +
                        "SET showstopwatch = ? " +
                        "WHERE username = ?;"
        );
        setAccountSettings.setString(2, account.getUsername());
    }

    /**
     * Set this user's settings.
     *
     * @param settings The desired settings.
     */
    @Override
    public void setSettings(SettingsI settings) throws SQLException {
        setAccountSettings.setBoolean(1, settings.getStopwatchIsEnabled());
    }

    /**
     * Get this user's settings.
     *
     * @return A settings object representing the current settings for the user whose account was passed into the
     * constructor of this object.
     * @throws SQLException If something goes wrong with the database connection.
     */
    @Override
    public SettingsI getSettings() throws SQLException {
        return new Settings(false);
    }
}
