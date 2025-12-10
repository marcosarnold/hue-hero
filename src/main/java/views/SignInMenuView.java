package main.java.views;

import javax.swing.*;
import java.awt.Font;

/*
 * This class represents the "Sign-In" Menu
 * Extends the Menu class and provides a landing user interface for entering a username.
 */
public class SignInMenuView extends Menu {

    private JTextField nameField;

    // "Sign-In" Menu Constructor
    public SignInMenuView() {
        super();
        setupUI();
    }

    // Sets up Java Swing components for the "Sign-In" Menu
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

    /*
     * This method handles the sign-in process when the user presses Enter
     * It retrieves the username, validates it, and transitions to the Main Menu
     */
    private void signIn() {
        String username = nameField.getText();

        // Simple validation to check if username is not empty
        if (!username.isEmpty()) {
            frame.getContentPane().removeAll();

            // Open "Main Menu" using the existing frame
            MainMenuView mainMenu = new MainMenuView(frame);
            mainMenu.setupUI();

            frame.revalidate();
            frame.repaint();
        }
    }
}
