import views.SignInMenuView;

import javax.swing.*;
import java.sql.Connection;

public class Main {
    public static void main(String[] args) {
        try {
            Connection connection = controllers.ConnectionFactory.getConnection();
            JFrame frame = new JFrame();
            SignInMenuView signInMenu = new SignInMenuView(frame, connection);
            signInMenu.display();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
