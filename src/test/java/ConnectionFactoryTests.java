import controllers.ConnectionFactory;
import io.github.cdimascio.dotenv.Dotenv;
import models.Template;
import models.TemplateI;
import org.junit.jupiter.api.*;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.Buffer;
import java.nio.BufferOverflowException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
// This is kinda gross, but it'll have to do
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ConnectionFactoryTests {
    Connection connection;

    @Test
    @Order(1)
    void testGetConnection() {
        // This test WILL NOT WORK if the environment isn't set up properly
        try {
            this.connection = ConnectionFactory.getConnection();
        } catch (SQLException e) {
            fail("Error in DB connection (possibly broken environment)", e);
        } catch (IllegalStateException e) {
            fail("Error in configuration (this is an environment issue)", e);
        }

        assert(true);
    }

    // oh god is this gonna work or am I gonna have to do something really really weird
    void checkColumns(ResultSet columns, String[] expectedFields, String[] expectedTypes, String[] expectedKeys, String tableName)
            throws SQLException {
        if (expectedFields.length != expectedTypes.length || expectedTypes.length != expectedKeys.length) {
            throw new RuntimeException("Unequal array lengths passed to checkColumns()");
        }

        for (int i = 0; i < expectedFields.length; i++) {
            columns.next();
            Assertions.assertEquals(columns.getString("Field"), expectedFields[i], "With table: " + tableName);
            Assertions.assertEquals(columns.getString("Type"), expectedTypes[i], "With table: " + tableName + "\nAnd field: " + columns.getString("Field"));
            Assertions.assertEquals(columns.getString("Key"), expectedKeys[i], "With table: " + tableName + "\nAnd field: " + columns.getString("Field"));
        }
    }

    @Test
    @Order(2)
    void testCreateTables() {
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        if (dotenv.get("IN_CI") != null && dotenv.get("IN_CI").equals("1")) {
            try {
                PreparedStatement statement = connection.prepareStatement("DROP TABLE IF EXISTS account;");
                statement.executeUpdate();
                statement = connection.prepareStatement("DROP TABLE IF EXISTS availablecolors;");
                statement.executeUpdate();
                statement = connection.prepareStatement("DROP TABLE IF EXISTS cell;");
                statement.executeUpdate();
                statement = connection.prepareStatement("DROP TABLE IF EXISTS settings;");
                statement.executeUpdate();
                statement = connection.prepareStatement("DROP TABLE IF EXISTS template;");
                statement.executeUpdate();
                statement = connection.prepareStatement("DROP TABLE IF EXISTS usertemplate;");
                statement.executeUpdate();
                statement = connection.prepareStatement("DROP TABLE IF EXISTS usertemplatecell;");
                statement.executeUpdate();
            } catch (SQLException e) {
                fail("Error in DB connection (possibly broken environment)", e);
            }
        }
        try {
            ConnectionFactory.createTables(this.connection);
        } catch (SQLException e) {
            fail("Error in DB connection (possibly broken environment)", e);
        }

        try {
            PreparedStatement statement = connection.prepareStatement("DESCRIBE account;");
            ResultSet columns = statement.executeQuery();
            // Block here is used to keep the expected_____ vars confined to a scope so we don't have a Weird Java Array
            // Syntax moment
            {
                String[] expectedFields = {"username"};
                String[] expectedTypes = {"varchar(32)"};
                String[] expectedKeys = {"PRI"};
                checkColumns(columns, expectedFields, expectedTypes, expectedKeys, "account");
            }

            statement = connection.prepareStatement("DESCRIBE availablecolors;");
            columns = statement.executeQuery();
            {
                String[] expectedFields = {"tid", "colorr", "colorg", "colorb"};
                String[] expectedTypes = {"int", "int", "int", "int"};
                String[] expectedKeys = {"", "", "", ""};
                checkColumns(columns, expectedFields, expectedTypes, expectedKeys, "availablecolors");
            }

            statement = connection.prepareStatement("DESCRIBE cell;");
            columns = statement.executeQuery();
            {
                String[] expectedFields = {"tid", "colorr", "colorg", "colorb", "number", "x", "y"};
                String[] expectedTypes = {"int", "int", "int", "int", "int", "int", "int"};
                String[] expectedKeys = {"", "", "", "", "", "PRI", "PRI"};
                checkColumns(columns, expectedFields, expectedTypes, expectedKeys, "cell");
            }

            statement = connection.prepareStatement("DESCRIBE settings;");
            columns = statement.executeQuery();
            {
                String[] expectedFields = {"showstopwatch", "username"};
                String[] expectedTypes = {"tinyint(1)", "varchar(32)"};
                String[] expectedKeys = {"", ""};
                checkColumns(columns, expectedFields, expectedTypes, expectedKeys, "settings");
            }

            statement = connection.prepareStatement("DESCRIBE template;");
            columns = statement.executeQuery();
            {
                String[] expectedFields = {"id", "height", "width"};
                String[] expectedTypes = {"int", "int", "int"};
                String[] expectedKeys = {"PRI", "", ""};
                checkColumns(columns, expectedFields, expectedTypes, expectedKeys, "template");
            }

            statement = connection.prepareStatement("DESCRIBE usertemplate;");
            columns = statement.executeQuery();
            {
                String[] expectedFields = {"username", "tid", "inprogress", "stopwatch"};
                String[] expectedTypes = {"varchar(32)", "int", "tinyint(1)", "int"};
                String[] expectedKeys = {"", "", "", ""};
                checkColumns(columns, expectedFields, expectedTypes, expectedKeys, "usertemplate");
            }

            statement = connection.prepareStatement("DESCRIBE usertemplatecell;");
            columns = statement.executeQuery();
            {
                String[] expectedFields = {"x", "y", "username", "tid", "isfilled"};
                String[] expectedTypes = {"int", "int", "varchar(32)", "int", "tinyint(1)"};
                String[] expectedKeys = {"", "", "", "", ""};
                checkColumns(columns, expectedFields, expectedTypes, expectedKeys, "usertemplatecell");
            }

        } catch (SQLException e) {
            fail(e);
        }
    }

    private void checkTemplateObject(TemplateI template, int expectedWidth, int expectedHeight) {
        Assertions.assertEquals(expectedWidth, template.getWidth());
        Assertions.assertEquals(expectedHeight, template.getHeight());

        Assertions.assertEquals(new Color(255, 255, 255),
                template.getCell(expectedWidth, expectedHeight).getColor());
        Assertions.assertEquals(new Color(255, 255, 255),
                template.getCell(0, 0).getColor());
        Assertions.assertEquals(new Color(214, 44, 44),
                template.getCell(1, 1).getColor());
        Assertions.assertEquals(new Color(255, 255, 255),
                template.getCell(0, expectedHeight).getColor());
        Assertions.assertEquals(new Color(255, 255, 255),
                template.getCell(expectedWidth, 0).getColor());
    }

    private void checkCell(Color color, int x, int y, PreparedStatement getCell) throws SQLException {
        getCell.setInt(2, x);
        getCell.setInt(3, y);

        ResultSet cell = getCell.executeQuery();
        cell.next();

        Assertions.assertEquals(color.getRed(), cell.getInt("colorr"));
        Assertions.assertEquals(color.getGreen(), cell.getInt("colorg"));
        Assertions.assertEquals(color.getBlue(), cell.getInt("colorb"));
    }

    private void checkTemplateTable(TemplateI template, int expectedWidth, int expectedHeight) throws SQLException {
        PreparedStatement getCell = connection.prepareStatement(
                "SELECT colorr,colorg,colorb,number " +
                        "FROM cell " +
                        "WHERE tid = ? " +
                        "AND x = ? " +
                        "AND y = ?;"
        );
        getCell.setInt(1, template.getTemplateID());

        PreparedStatement getTemplate = connection.prepareStatement(
                "SELECT height,width " +
                        "FROM template " +
                        "WHERE id = ?"
        );
        getTemplate.setInt(1, template.getTemplateID());

        ResultSet templateResult = getTemplate.executeQuery();
        templateResult.next();
        Assertions.assertEquals(expectedWidth, templateResult.getInt("width"));
        Assertions.assertEquals(expectedHeight, templateResult.getInt("height"));

        checkCell(
                new Color(255, 255, 255),
                expectedWidth,
                expectedHeight,
                getCell
        );

        checkCell(
                new Color(255, 255, 255),
                0,
                0,
                getCell
        );

        checkCell(
                new Color(214, 44, 44),
                1,
                1,
                getCell
        );

        checkCell(
                new Color(255, 255, 255),
                0,
                expectedHeight,
                getCell
        );

        checkCell(
                new Color(255, 255, 255),
                expectedWidth,
                0,
                getCell
        );
    }

    @Test
    @Order(3)
    void testCreateTemplate() throws IOException, SQLException {
        InputStream imageStream = Thread.currentThread()
                .getContextClassLoader()
                // We bundle the PNG into the binary because it guarantees that we won't have weird environment issues
                // in CI and it *should* only get compiled into the test binary, so we're not worrying about it
                // increasing the size of distributed binaries or anything
                .getResourceAsStream("test_heart.png");
        BufferedImage image = ImageIO.read(imageStream);

        TemplateI template = ConnectionFactory.createTemplate(connection, image);

        checkTemplateObject(template, image.getWidth(), image.getHeight());
        checkTemplateTable(template, image.getWidth(), image.getHeight());
    }

    // quick-and-dirty dummy test to figure out the pixel color values of the test image
    @Test
    @Disabled
    void printCellColorValues() throws IOException {
        InputStream imageStream = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream("test_heart.png");
        BufferedImage image = ImageIO.read(imageStream);

        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int rgb = image.getRGB(x, y);
                int r = (rgb >> 16) & 0xff;
                int g = (rgb >> 8) & 0xff;
                int b = rgb & 0xff;

                System.out.print(r + ",");
                System.out.print(g + ",");
                System.out.print(b + ",");
                System.out.print(" ");
            }
            System.out.println();
        }
    }
}
