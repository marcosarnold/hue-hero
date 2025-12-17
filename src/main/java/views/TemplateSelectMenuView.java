package views;

import controllers.TemplatesListController;
import models.AccountI;
import models.TemplateI;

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
    public TemplateSelectMenuView(JFrame frame, Connection connection, AccountI account) throws SQLException {
        super(frame, connection, account);
        setupUI(connection);  // build specific UI for this menu
    }
    /**
     *  Sets up Java Swing components for the "Template Select" Menu
     *  Adds the Title, back button, and template options.
     */
    private void setupUI(Connection connection) throws SQLException {
        TemplatesListController controller = new TemplatesListController(connection);
        TemplateI[] templates = controller.getTemplates();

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
        int xbound = 35;
        int ybound = 200;
        for (TemplateI template : templates) {
            String templateName = template.getName().toLowerCase().trim();
            ImageIcon image = new ImageIcon("assets/" + templateName + ".png");
            Image scaledImage = image.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
            ImageIcon scaledIcon = new ImageIcon(scaledImage);
            JButton templateButton = new JButton(scaledIcon);
            templateButton.setBounds(xbound, ybound, 100, 100);
            xbound += 110;
            if (xbound == 475) {
                ybound += 150;
                xbound = 35;
            }
            frame.add(templateButton);
            templateButton.addActionListener(e -> {
                try {
                    toTemplate(template);
                } catch (SQLException ex) {
                    throw new RuntimeException(ex);
                }
            });
        }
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
    private void toTemplate(TemplateI template) throws SQLException {
        frame.getContentPane().removeAll();
        TemplateView view = new TemplateView(frame, bigConnection, currentAccount, template);
        view.display();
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
            SettingsDialog dialog = null;
            try {
                dialog = new SettingsDialog(frame, currentAccount, bigConnection);
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
            dialog.setVisible(true);
        });

        frame.add(settingsButton);
    }
}