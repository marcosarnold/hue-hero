package views;

import com.sun.tools.javac.Main;
import controllers.UserManagementController;
import controllers.UserManagementControllerI;
import models.AccountI;

import javax.swing.*;
import java.awt.Font;
import java.sql.Connection;
import java.sql.SQLException;


/*
 * This class represents the "Sign-In" Menu
 * Extends the Menu class and provides a landing user interface for entering a username.
 */
public class SignInMenuView extends Menu {

    // Text Field for Username Input
    private JTextField nameField;
    private UserManagementControllerI userController;
    private Connection connection;

    /**
     * This method is a constructor for the SignInMenu View class
     * @param frame- the GUI frame to render the template on
     * @param connection - the connection to the SQL database
     * @throws SQLException
     */
    public SignInMenuView(JFrame frame, Connection connection) throws SQLException {
        super(frame, connection, null);
        this.userController = new UserManagementController(connection);
        setupUI();

    }

    /**
     *  Sets up Java Swing components for the "Sign-In" Menu
     *  Adds the Title, Username text field, and configures Action Listeners.
      */
    private void setupUI() {
        // "Hue Hero" JLabel 
        JLabel title = new JLabel("<html>HUE<br>HERO</html>");
        title.setFont(new Font("Arial", Font.BOLD, 60));
        title.setBounds(100, 60, 300, 150);
        frame.add(title);

        // "Enter your name:" JLabel
        JLabel nameLabel = new JLabel("Enter your name:");
        nameLabel.setFont(new Font("Arial", Font.PLAIN, 20));
        nameLabel.setBounds(100, 230, 300, 30);
        frame.add(nameLabel);

        // Username JTextField
        nameField = new JTextField();
        nameField.setFont(new Font("Arial", Font.PLAIN, 20));
        nameField.setBounds(100, 270, 300, 40);
        frame.add(nameField);

        // Action Listener for Enter on Username JTextField
        nameField.addActionListener(e -> signIn());
    }

    /**
     * Handles the sign-in process: retrieves or creates an Account via the controller
     */
    private void signIn(){
        String username = nameField.getText().trim();

        // Show Error Message if Username field is Empty
        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Please enter a username. Thank you!",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // Get or create account
            AccountI account = userController.getAccount(username);
            System.out.println("Signed in as: " + account.getUsername());
            currentAccount = account;
            toMainMenu();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Database error. Try again.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * This method directs the user to the Main Menu View
     */
    private void toMainMenu(){
        frame.getContentPane().removeAll();
        MainMenuView mainMenu = new MainMenuView(frame, bigConnection, currentAccount);
        mainMenu.display();
        frame.revalidate();
        frame.repaint();
    }
}
