import controllers.ConnectionFactory;
import controllers.SettingsController;
import controllers.UserManagementController;
import models.AccountI;
import models.Settings;
import models.SettingsI;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


public class SettingsControllerTest {
    private static Connection connection;

    // This is tested elsewhere, so we assume it works for these tests.
    @BeforeAll
    static void setUp() throws SQLException {
        connection = ConnectionFactory.getConnection();
        // This won't do anything if the tables already exist
        ConnectionFactory.createTables(connection);
    }

    @Test
    void testSetSettings() throws SQLException {
        final String username = "test user";
        UserManagementController userManagementController = new UserManagementController(connection);
        AccountI testUser = userManagementController.getAccount(username);
        SettingsController settingsController = new SettingsController(connection, testUser);

        settingsController.setSettings(true, true);

        PreparedStatement statement = connection.prepareStatement(
                "SELECT username,showstopwatch,musicenabled " +
                        "FROM settings " +
                        "WHERE username = ?;"
        );
        statement.setString(1, username);
        ResultSet result = statement.executeQuery();

        result.next();
        Assertions.assertEquals(username, result.getString("username"));
        Assertions.assertTrue(result.getBoolean("showstopwatch"));
        Assertions.assertTrue(result.getBoolean("musicenabled"));
    }
}
