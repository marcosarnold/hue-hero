import controllers.ConnectionFactory;
import controllers.TemplatesListController;
import models.TemplateI;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;

public class TemplatesListControllerTest {
    private static Connection connection;

    // This is tested elsewhere, so we assume it works for these tests.
    @BeforeAll
    static void setUp() throws SQLException {
       connection = ConnectionFactory.getConnection();
        // This won't do anything if the tables already exist
        ConnectionFactory.createTables(connection);
    }

    @Test
    void testGetTemplates() throws IOException, SQLException {
        final String TEMPLATE_NAME = "test heart";
        InputStream is = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream("test_heart.png");
        BufferedImage image = ImageIO.read(is);
        Assertions.assertNotNull(ConnectionFactory.createTemplate(connection, image, TEMPLATE_NAME));

        TemplatesListController templatesListController = new TemplatesListController(connection);
        TemplateI[] templates = templatesListController.getTemplates();

        TemplateI template = null;
        for (TemplateI t: templates) {
            if (t.getName().equals(TEMPLATE_NAME)) {
                template = t;
            }
        }

        Assertions.assertNotNull(template);
        Assertions.assertEquals(TEMPLATE_NAME, template.getName());

        Assertions.assertEquals(new Color(255, 255, 255),
                template.getCell(0, 0).getColor());
        Assertions.assertEquals(new Color(255, 255, 255),
                template.getCell(template.getWidth() - 1, template.getHeight() - 1).getColor());
        Assertions.assertEquals(new Color(214, 44, 44),
                template.getCell(2, 1).getColor());
    }
}
