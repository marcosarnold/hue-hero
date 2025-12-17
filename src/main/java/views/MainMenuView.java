package views;

import models.Account;
import models.AccountI;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.SQLException;

/*
 * This class represents the "Main" Menu
 * Extends the Menu class and provides the user with options for where to navigate next.
 */
public class MainMenuView extends Menu {

    /**
     * This method is a constructor for the Main Menu View class
     * @param frame- the GUI frame to render the template on
     * @param connection - the connection to the SQL database
     * @param account - the current account the user is logged in with
     * @throws SQLException
     */
    public MainMenuView(JFrame frame, Connection connection, AccountI account) {
        super(frame, connection, account);
        setupUI();
    }
    /**
     *  Sets up Java Swing components for the "Main" Menu
     *  Adds the Title, template select option, and leaderboard option.
     */
    public void setupUI() {
        JLabel title = new JLabel("MAIN MENU");
        title.setFont(new Font("Arial", Font.BOLD, 60));
        title.setBounds(50, 10, 400, 150);
        title.setHorizontalAlignment(JLabel.CENTER);
        frame.add(title);

        JButton templateSelectButton = new JButton("Template Select");
        templateSelectButton.setFont(new Font("Arial", Font.PLAIN, 20));
        templateSelectButton.setBounds(150, 200, 200, 50);
        frame.add(templateSelectButton);
        templateSelectButton.addActionListener(e -> {
            try {
                toTemplateSelect();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        });

        JButton leaderboardButton = new JButton("Leaderboard");
        leaderboardButton.setFont(new Font("Arial", Font.PLAIN, 20));
        leaderboardButton.setBounds(150, 270, 200, 50);
        frame.add(leaderboardButton);
        leaderboardButton.addActionListener(e -> toLeaderboard());

        addSettingsButton();
    }

    /**
     * This method directs the user to the Template Select Menu
     */
    private void toTemplateSelect() throws SQLException {
        frame.getContentPane().removeAll();
        TemplateSelectMenuView templateSelect = new TemplateSelectMenuView(frame, bigConnection, currentAccount);
        templateSelect.display();
        frame.revalidate();
        frame.repaint();
    }

    /**
     * This method directs the user to the Leaderboard View
     */
    private void toLeaderboard(){
        frame.getContentPane().removeAll();
        LeaderBoardView leaderboard = new LeaderBoardView(frame, bigConnection, currentAccount, SourceView.MAIN_MENU);
        leaderboard.display();
        frame.revalidate();
        frame.repaint();
    }

    /**
     * Adds a small settings button to the top right corner
     */
    private void addSettingsButton(){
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

