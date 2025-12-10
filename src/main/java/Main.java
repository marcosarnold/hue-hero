import views.SignInMenuView;
import java.sql.Connection;

public class Main {
    public static void main(String[] args) {
        try {
            Connection connection = controllers.ConnectionFactory.getConnection();
            SignInMenuView signInMenu = new SignInMenuView(connection);
            signInMenu.display();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
