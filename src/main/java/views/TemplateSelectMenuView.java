package views;

import models.AccountI;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.SQLException;

/*
 * This class represents the "Template Select" Menu
 * Extends the Menu class and provides template options for the user to choose from.
 */
public class TemplateSelectMenuView extends Menu {

    /**
     * This method is a constructor for the Template Select Menu View class
     * @param frame- the GUI frame to render the template on
     * @param connection - the connection to the SQL database
     * @param account - the current account the user is logged in with
     * @throws SQLException
     */
    public TemplateSelectMenuView(JFrame frame, Connection connection, AccountI account) {
        super(frame, connection, account);
        setupUI();  // build specific UI for this menu
    }
    /**
     *  Sets up Java Swing components for the "Template Select" Menu
     *  Adds the Title, back button, and template options.
     */
    private void setupUI(){
        JLabel title = new JLabel("TEMPLATES");
        title.setFont(new Font("Arial", Font.BOLD, 60));
        title.setBounds(50, 10, 400, 150);
        title.setHorizontalAlignment(JLabel.CENTER);
        frame.add(title);

        JButton backToSelectButton = new JButton("Back");
        backToSelectButton.setBounds(10, 10, 100, 25);
        frame.add(backToSelectButton);
        backToSelectButton.addActionListener(e -> toMainMenu());

        addSettingsButton();


        // Load image
        ImageIcon original = new ImageIcon("assets/heart.png");

        // Choose size you want (change these)
        int newW = 150;   // width
        int newH = 150;   // height

        // Resize icon
        java.awt.Image scaledImg = original.getImage().getScaledInstance(newW, newH, java.awt.Image.SCALE_SMOOTH);
        ImageIcon heartImage = new ImageIcon(scaledImg);

        JLabel heartTemplate = new JLabel(heartImage);

        int frameW = frame.getWidth();
        int frameH = frame.getHeight();

        // Center it
        int centerX = (frameW - newW) / 2;
        int centerY = (frameH - newH) / 2;

        // Optional offsets
        int offsetX = -80;
        int offsetY = -10;

        heartTemplate.setBounds(centerX + offsetX, centerY + offsetY, newW, newH);

        // Make clickable
        heartTemplate.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseReleased(java.awt.event.MouseEvent e) {
                System.out.println("Heart template clicked!");
                try {
                    toTemplate();
                } catch (SQLException ex) {
                    throw new RuntimeException(ex);
                }
            }
        });

        frame.add(heartTemplate);
        frame.repaint();
    }

    /**
     * This method directs the user to the Main Menu View
     */
    private void toMainMenu(){
        frame.getContentPane().removeAll();
        MainMenuView mainMenuView = new MainMenuView(frame, bigConnection, currentAccount);
        mainMenuView.display();
        frame.revalidate();
        frame.repaint();
    }

    /**
     * This method directs the user to the Template View
     */
    private void toTemplate() throws SQLException {
        frame.getContentPane().removeAll();
        TemplateView template = new TemplateView(frame, bigConnection, currentAccount);
        template.display();
        frame.revalidate();
        frame.repaint();
    }

    /**
     * Adds a small settings button to the top right corner
     */
    private void addSettingsButton() {
        JButton settingsButton = new JButton("⚙");
        settingsButton.setFont(new Font("Arial", Font.PLAIN, 18));
        settingsButton.setBounds(440, 10, 40, 40);
        settingsButton.setFocusPainted(false);

        settingsButton.addActionListener(e -> {
            SettingsDialog dialog = new SettingsDialog(frame, currentAccount.getUsername());
            dialog.setVisible(true);
        });

        frame.add(settingsButton);
    }
}