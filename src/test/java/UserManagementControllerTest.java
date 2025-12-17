import controllers.ConnectionFactory;
import controllers.UserManagementController;
import models.AccountI;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserManagementControllerTest {
    private static Connection connection;

    // This is tested elsewhere, so we assume it works for these tests.
    @BeforeAll
    static void setUp() throws SQLException {
       connection = ConnectionFactory.getConnection();
        // This won't do anything if the tables already exist
        ConnectionFactory.createTables(connection);
    }

    @Test
    void testGetUser() throws SQLException {
        final String USERNAME = "test user";

        PreparedStatement getAccounts = connection.prepareStatement(
                "SELECT username " +
                        "FROM account;"
        );

        PreparedStatement statement = connection.prepareStatement(
                "CREATE TABLE accountbackup " +
                        "LIKE account;"
        );
        statement.executeUpdate();

        statement = connection.prepareStatement(
                "INSERT INTO accountbackup " +
                        "SELECT * FROM account;"
        );
        statement.executeUpdate();

        statement = connection.prepareStatement(
                "DELETE FROM account;"
        );
        statement.executeUpdate();

        ResultSet result = getAccounts.executeQuery();
        Assertions.assertFalse(result.next());

        UserManagementController userManagementController = new UserManagementController(connection);
        AccountI account = userManagementController.getAccount(USERNAME);
        Assertions.assertNotNull(account);
        Assertions.assertEquals(USERNAME, account.getUsername());

        result = getAccounts.executeQuery();
        result.next();
        Assertions.assertEquals(USERNAME, result.getString("username"));

        account = userManagementController.getAccount(USERNAME);
        result = getAccounts.executeQuery();
        // Goofy way of checking if there's only one entry in the accounts table
        Assertions.assertTrue(result.next());
        Assertions.assertFalse(result.next());

        statement = connection.prepareStatement(
                "DELETE FROM account;"
        );
        statement.executeUpdate();

        statement = connection.prepareStatement(
                "INSERT INTO account " +
                        "SELECT * FROM accountbackup;"
        );
        statement.executeUpdate();

        statement = connection.prepareStatement(
                "DROP TABLE accountbackup"
        );
        statement.executeUpdate();
    }
}
