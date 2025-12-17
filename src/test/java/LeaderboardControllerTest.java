import controllers.ConnectionFactory;
import controllers.LeaderboardController;
import models.AccountI;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Arrays;

public class LeaderboardControllerTest {
    private static Connection connection;

    // This is tested elsewhere, so we assume it works for these tests.
    @BeforeAll
    static void setUp() throws SQLException {
        connection = ConnectionFactory.getConnection();
        // This won't do anything if the tables already exist
        ConnectionFactory.createTables(connection);
    }

    @Test
    void testGetCurrentLeaderboard() throws SQLException {
        PreparedStatement statement = connection.prepareStatement(
                "REPLACE INTO account(username) " +
                        "VALUES('test user');"
        );
        statement.executeUpdate();

        statement = connection.prepareStatement(
                "REPLACE INTO template(name, height, width, difficulty) " +
                        "VALUES('little baby test template', 2, 2, 1);"
        );
        statement.executeUpdate();

        statement = connection.prepareStatement(
                "REPLACE INTO usertemplate(username, tname, inprogress, stopwatch, usedautofill) " +
                        "VALUES('test user', 'little baby test template', 0, 67, 0);"
        );
       statement.executeUpdate();

        LeaderboardController leaderboardController = new LeaderboardController(connection);
        AccountI[] leaderboard = leaderboardController.getCurrentLeaderboard();

        AccountI testUser = null;
        for (AccountI account: leaderboard) {
            if (account.getUsername().equals("test user")) {
                testUser = account;
            }
        }

        Assertions.assertNotNull(testUser);

        Assertions.assertEquals(((2 * 2) * 679) / (67 / 10), testUser.getScore());
    }

    @Test
    void testGetCurrentLeaderboardNoEntries() throws SQLException {
        PreparedStatement statement = connection.prepareStatement(
                "CREATE TABLE usertemplatebackup " +
                        "LIKE usertemplate;"
        );
        statement.executeUpdate();

        statement = connection.prepareStatement(
                "CREATE TABLE templatebackup " +
                        "LIKE template;"
        );
        statement.executeUpdate();

        statement = connection.prepareStatement(
                "INSERT INTO templatebackup " +
                        "SELECT * FROM template;"
        );
        statement.executeUpdate();

        statement = connection.prepareStatement(
                "INSERT INTO usertemplatebackup " +
                        "SELECT * FROM usertemplate;"
        );
        statement.executeUpdate();

        statement = connection.prepareStatement(
                "DELETE FROM usertemplate;"
        );
        statement.executeUpdate();

        statement = connection.prepareStatement(
                "DELETE FROM template;"
        );
        statement.executeUpdate();

        LeaderboardController leaderboardController = new LeaderboardController(connection);
        AccountI[] leaderboard = leaderboardController.getCurrentLeaderboard();

        Assertions.assertEquals(0, leaderboard.length);

        statement = connection.prepareStatement(
                "INSERT INTO template " +
                        "SELECT * FROM templatebackup;"
        );
        statement.executeUpdate();

        statement = connection.prepareStatement(
                "INSERT INTO usertemplate " +
                        "SELECT * FROM usertemplatebackup;"
        );
        statement.executeUpdate();

        statement = connection.prepareStatement(
                "DROP TABLE templatebackup;"
        );
        statement.executeUpdate();

        statement = connection.prepareStatement(
                "DROP TABLE usertemplatebackup;"
        );
        statement.executeUpdate();
    }

    @Test
    void testAutoFill() throws SQLException {
        PreparedStatement statement = connection.prepareStatement(
                "REPLACE INTO account(username) " +
                        "VALUES('test user');"
        );
        statement.executeUpdate();

        statement = connection.prepareStatement(
                "REPLACE INTO template(name, height, width, difficulty) " +
                        "VALUES('little baby test template', 2, 2, 1);"
        );
        statement.executeUpdate();

        statement = connection.prepareStatement(
                "REPLACE INTO usertemplate(username, tname, inprogress, stopwatch, usedautofill) " +
                        "VALUES('test user', 'little baby test template', 0, 67, 1);"
        );
        statement.executeUpdate();

        LeaderboardController leaderboardController = new LeaderboardController(connection);
        AccountI[] leaderboard = leaderboardController.getCurrentLeaderboard();

        AccountI testUser = null;
        for (AccountI account: leaderboard) {
            if (account.getUsername().equals("test user")) {
                testUser = account;
            }
        }

        Assertions.assertNotNull(testUser);

        Assertions.assertEquals(0, testUser.getScore());
    }
}
