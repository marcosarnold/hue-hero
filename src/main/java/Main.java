import controllers.ConnectionFactory;
import views.SignInMenuView;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.sql.Connection;

public class Main {
    public static void main(String[] args) {

        try {
            Connection connection = controllers.ConnectionFactory.getConnection();

            if (args.length == 2 && args[0].equals("--add-template")) {
                File imageFile = new File(args[1]);
                BufferedImage image = ImageIO.read(imageFile);

                ConnectionFactory.createTemplate(connection, image);
                return;
            }

            SignInMenuView signInMenu = new SignInMenuView(connection);
            signInMenu.display();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
