import controllers.ConnectionFactory;
import controllers.SettingsController;
import controllers.StopwatchController;
import controllers.UserManagementController;
import models.AccountI;
import models.TemplateI;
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
import java.sql.ResultSet;
import java.sql.SQLException;

public class StopwatchControllerTest {
    private static Connection connection;
    private StopwatchController stopwatchController;

    // This is tested elsewhere, so we assume it works for these tests.
    @BeforeAll
    static void setUp() throws SQLException {
        connection = ConnectionFactory.getConnection();
        // This won't do anything if the tables already exist
        ConnectionFactory.createTables(connection);
    }

    // Put this here instead of in setUp so we don't have weird internal state changes of the stopwatchController
    // between different tests
    @BeforeEach
    void setUpEach() throws IOException, SQLException {
        final String USERNAME = "test user";
        UserManagementController userManagementController = new UserManagementController(connection);
        AccountI user = userManagementController.getAccount(USERNAME);

        InputStream is = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream("test_heart.png");
        BufferedImage image = ImageIO.read(is);
        TemplateI template = ConnectionFactory.createTemplate(connection, image, "test heart");

        stopwatchController = new StopwatchController(connection, user, template);
    }

    @Test
    void testUserActivity() throws InterruptedException {
        Assertions.assertEquals(0, stopwatchController.getCurrentTime(false));
        Thread.sleep(30000);
        Assertions.assertEquals(30, stopwatchController.getCurrentTime(false));
        Thread.sleep(30000);
        Assertions.assertEquals(60, stopwatchController.getCurrentTime(false));
        Thread.sleep(5000);
        Assertions.assertEquals(60, stopwatchController.getCurrentTime(true));
        Thread.sleep(5000);
        Assertions.assertEquals(65, stopwatchController.getCurrentTime(true));
    }

    @Test
    void testUserIsInactive() throws InterruptedException {
        Assertions.assertEquals(0, stopwatchController.getCurrentTime(true));
        stopwatchController.setUserIsInactive(true);
        Thread.sleep(5000);
        Assertions.assertEquals(0, stopwatchController.getCurrentTime(true));
        Thread.sleep(5000);
        Assertions.assertEquals(5, stopwatchController.getCurrentTime(true));
    }
}
