import controllers.ConnectionFactory;
import views.SignInMenuView;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.swing.*;
import java.sql.Connection;

public class Main {
    public static void main(String[] args) {

        try {
            Connection connection = controllers.ConnectionFactory.getConnection();

            if (args.length == 4 && args[0].equals("--add-template") && args[2].equals("--name")) {
                File imageFile = new File(args[1]);
                BufferedImage image = ImageIO.read(imageFile);

                ConnectionFactory.createTemplate(connection, image, args[3]);
                return;
            } else if (args.length >= 1 && args[0].equals("--add-template")) {
                System.err.println(
                        "To add a template to the db, pass --add-template <path to template image> --name <name>");
                System.exit(1);
            }

            JFrame frame = new JFrame();
            SignInMenuView signInMenu = new SignInMenuView(frame, connection);
            signInMenu.display();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
