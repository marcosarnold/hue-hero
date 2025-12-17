import controllers.*;
import models.AccountI;
import models.TemplateI;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TemplateControllerTest {
    private static Connection connection;
    private TemplateI template;
    private AccountI account;
    private TemplateController templateController;

    // This is tested elsewhere, so we assume it works for these tests.
    @BeforeAll
    static void setUp() throws SQLException {
       connection = ConnectionFactory.getConnection();
        // This won't do anything if the tables already exist
        ConnectionFactory.createTables(connection);
    }

    @BeforeEach
    void setUpEach() throws IOException, SQLException {
        UserManagementController userManagementController = new UserManagementController(connection);
        account = userManagementController.getAccount("test user");

        InputStream is = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream("test_heart.png");
        BufferedImage image = ImageIO.read(is);
        template = ConnectionFactory.createTemplate(connection, image, "test heart");

        templateController = new TemplateController(connection, template, account);
    }

    @Test
    void testFillCell() {
        // TODO boundary check 0,4 and 4,0
        Assertions.assertFalse(templateController.fillCell(0, 0, new Color(0, 0, 0)));
        Assertions.assertFalse(template.getCell(0, 0).isFilled());
        Assertions.assertTrue(templateController.fillCell(0, 0, new Color(255, 255, 255)));
        Assertions.assertTrue(template.getCell(0, 0).isFilled());

        Assertions.assertFalse(templateController.fillCell(4, 4, new Color(32, 65, 78)));
        Assertions.assertFalse(template.getCell(template.getWidth() - 1, template.getHeight() - 1).isFilled());
        Assertions.assertTrue(templateController.fillCell(template.getWidth() - 1,
                template.getWidth() - 1,
                new Color(255, 255, 255)));
        Assertions.assertTrue(template.getCell(4, 4).isFilled());

        Assertions.assertFalse(templateController.fillCell(1, 1, new Color(255, 255, 255)));
        Assertions.assertFalse(template.getCell(1, 1).isFilled());
        Assertions.assertTrue(templateController.fillCell(1, 1, new Color(214, 44, 44)));
        Assertions.assertTrue(template.getCell(1, 1).isFilled());
    }

    public static class FakeStopwatchController implements StopwatchControllerI {
        private int currentTime;

        protected FakeStopwatchController() {
            this.currentTime = 0;
        }

        /**
         * Gets the current time on the stopwatch.
         *
         * @param userActivity Whether the user has been active since the last tick. This is used to determine how long
         *                     it's been since the user was active so we can pause the stopwatch after 1 minute of
         *                     inactivity, so it's very important that it is set accurately.
         * @return The current time on the stopwatch.
         */
        @Override
        public int getCurrentTime(boolean userActivity) {
            return currentTime;
        }

        /**
         * Sets if the user is inactive now. Used to pause the stopwatch if the user has clicked away from the window.
         *
         * @param userIsInactive True if the user is inactive now.
         */
        @Override
        public void setUserIsInactive(boolean userIsInactive) {}

        protected void setCurrentTime(int currentTime) {
            this.currentTime = currentTime;
        }
    }

    @Test
    void testCalculateScore() {
        FakeStopwatchController stopwatchController = new FakeStopwatchController();
        Assertions.assertEquals(0,
                templateController.calculateScore(stopwatchController, false));

        Assertions.assertTrue(templateController.fillCell(0, 0, new Color(255, 255, 255)));
        Assertions.assertEquals(679,
                templateController.calculateScore(stopwatchController, false));

        Assertions.assertTrue(templateController.fillCell(1, 1, new Color(214, 44, 44)));
        Assertions.assertEquals(679 * 2,
                templateController.calculateScore(stopwatchController, false));

        stopwatchController.setCurrentTime(35);
        Assertions.assertEquals((679 * 2) / (35 / 10),
                templateController.calculateScore(stopwatchController, false));

        Assertions.assertEquals(0,
                templateController.calculateScore(stopwatchController, true));
    }

    @Test
    void testCloseTemplate() throws SQLException {
        FakeStopwatchController stopwatchController = new FakeStopwatchController();
        Assertions.assertTrue(templateController.fillCell(0, 0, new Color(255, 255, 255)));
        Assertions.assertTrue(templateController.fillCell(1, 1, new Color(214, 44, 44)));
        Assertions.assertTrue(templateController.fillCell(template.getWidth() - 1,
                template.getHeight() - 1,
                new Color(255, 255, 255)));

        stopwatchController.setCurrentTime(35);
        templateController.closeTemplate(stopwatchController, false);

        PreparedStatement statement = connection.prepareStatement(
                "SELECT isfilled " +
                        "FROM usertemplatecell " +
                        "WHERE x = ? " +
                        "AND y = ? " +
                        "AND username = ? " +
                        "AND tname = ?;"
        );
        statement.setString(3, account.getUsername());
        statement.setString(4, template.getName());

        statement.setInt(1, 0);
        statement.setInt(2, 0);
        ResultSet result = statement.executeQuery();
        result.next();
        Assertions.assertTrue(result.getBoolean("isfilled"));

        statement.setInt(1, 1);
        statement.setInt(2, 1);
        result = statement.executeQuery();
        result.next();
        Assertions.assertTrue(result.getBoolean("isfilled"));

        statement.setInt(1, template.getWidth() - 1);
        statement.setInt(2, template.getHeight() - 1);
        result = statement.executeQuery();
        result.next();
        Assertions.assertTrue(result.getBoolean("isfilled"));

        statement.setInt(1, template.getWidth() - 2);
        statement.setInt(2, template.getHeight() - 3);
        result = statement.executeQuery();
        result.next();
        Assertions.assertFalse(result.getBoolean("isfilled"));
    }

    @Test
    void testCloseTemplateFilled() throws SQLException {
        FakeStopwatchController stopwatchController = new FakeStopwatchController();
        stopwatchController.setCurrentTime(35);

        for (int x = 0; x < template.getWidth(); x++) {
            for (int y = 0; y < template.getHeight(); y++) {
                Assertions.assertTrue(templateController.fillCell(x, y, template.getCell(x, y).getColor()));
            }
        }

        templateController.closeTemplate(stopwatchController, false);

        PreparedStatement statement = connection.prepareStatement(
                "SELECT inprogress,stopwatch,usedautofill " +
                        "FROM usertemplate " +
                        "WHERE username = ? " +
                        "AND tname = ?;"
        );
        statement.setString(1, account.getUsername());
        statement.setString(2, template.getName());

        ResultSet result = statement.executeQuery();
        result.next();

        Assertions.assertFalse(result.getBoolean("inprogress"));
        Assertions.assertEquals(35, result.getInt("stopwatch"));
        Assertions.assertFalse(result.getBoolean("usedautofill"));
    }

    @Test
    void testCloseTemplateAutoFilled() throws SQLException {
        FakeStopwatchController stopwatchController = new FakeStopwatchController();
        stopwatchController.setCurrentTime(35);

        for (int x = 0; x < template.getWidth(); x++) {
            for (int y = 0; y < template.getHeight(); y++) {
                Assertions.assertTrue(templateController.fillCell(x, y, template.getCell(x, y).getColor()));
            }
        }

        templateController.closeTemplate(stopwatchController, true);

        PreparedStatement statement = connection.prepareStatement(
                "SELECT inprogress,stopwatch,usedautofill " +
                        "FROM usertemplate " +
                        "WHERE username = ? " +
                        "AND tname = ?;"
        );
        statement.setString(1, account.getUsername());
        statement.setString(2, template.getName());

        ResultSet result = statement.executeQuery();
        result.next();

        Assertions.assertFalse(result.getBoolean("inprogress"));
        Assertions.assertEquals(35, result.getInt("stopwatch"));
        Assertions.assertTrue(result.getBoolean("usedautofill"));
    }
}
