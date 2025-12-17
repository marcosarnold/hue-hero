package views;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Set;

import controllers.LeaderboardController;
import models.*;

/*
 * This class represents the "Leaderboard" Menu
 * Extends the Menu class and displays the current highest scoring users.
 */
public class LeaderBoardView extends Menu {
    private final SourceView source;
    private LeaderboardController lbController;

    /**
     * This method is a constructor for the Leaderboard View class
     * @param frame- the GUI frame to render the template on
     * @param connection - the connection to the SQL database
     * @param account - the current account the user is logged in with
     * @throws SQLException
     */
    public LeaderBoardView(JFrame frame, Connection connection, AccountI account, SourceView source) {
        super(frame, connection, account);
        this.source = source;

        try {
            lbController = new LeaderboardController(connection);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "Error connecting to leaderboard database: " + e.getMessage());
            e.printStackTrace();
        }

        JLabel title = new JLabel("LEADERBOARD");
        Font newFont = new Font("Arial", Font.BOLD, 60);
        title.setFont(newFont);
        title.setBounds(0, 35, 500, 60);
        title.setHorizontalAlignment(JLabel.CENTER);
        frame.add(title);

        createButtons();
        displayLeaderboard();
    }

    /**
     * Fetches and displays the leaderboard from the database
     */
    private void displayLeaderboard() {
        try {
            AccountI[] leaderboard = lbController.getCurrentLeaderboard();

            // Display top scores (limit to top 10 or however many you want)
            int numToDisplay = Math.min(10, leaderboard.length);

            for (int i = 0; i < numToDisplay; i++) {
                if (leaderboard[i] != null) {
                    String displayText = (i + 1) + ". " + leaderboard[i].getUsername() +
                            " - " + leaderboard[i].getScore() + " pts";
                    JLabel scoreLabel = new JLabel(displayText);
                    Font scoreFont = new Font("Arial", Font.PLAIN, 25);
                    scoreLabel.setFont(scoreFont);
                    scoreLabel.setForeground(Color.BLACK);
                    scoreLabel.setBounds(0, 125 + i * 50, 500, 30);
                    scoreLabel.setHorizontalAlignment(JLabel.CENTER);
                    frame.add(scoreLabel);
                }
            }

            // If no scores exist
            if (leaderboard.length == 0 || leaderboard[0] == null) {
                JLabel noScores = new JLabel("No scores yet. Be the first!");
                noScores.setFont(new Font("Arial", Font.ITALIC, 20));
                noScores.setForeground(Color.GRAY);
                noScores.setBounds(0, 150, 500, 30);
                noScores.setHorizontalAlignment(JLabel.CENTER);
                frame.add(noScores);
            }

        } catch (SQLException e) {
            JLabel errorLabel = new JLabel("Error loading leaderboard");
            errorLabel.setFont(new Font("Arial", Font.ITALIC, 20));
            errorLabel.setForeground(Color.RED);
            errorLabel.setBounds(0, 150, 500, 30);
            errorLabel.setHorizontalAlignment(JLabel.CENTER);
            frame.add(errorLabel);
            e.printStackTrace();
        }
    }

    /**
     * Creates button to next view after Leaderboard
     * */
    public void createButtons() {
        String buttonText;
        int buttonWidth; // default width

        if (source == SourceView.MAIN_MENU) {
            buttonText = "Return to Main Menu";
            buttonWidth = 220;
        } else if (source == SourceView.TEMPLATE_MENU) {
            buttonText = "Return to Template Select Menu";
            buttonWidth = 320; // wider for longer text
        } else {
            buttonText = "Return";
            buttonWidth = 150;
        }

        JButton returnButton = new JButton(buttonText);
        int x = (frame.getWidth() - buttonWidth) / 2;
        returnButton.setBounds(x, 360, buttonWidth, 50);
        returnButton.setFont(new Font("Arial", Font.PLAIN, 20));
        returnButton.addActionListener(e -> {
            try {
                previousMenuView();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        });
        frame.add(returnButton);
    }

    /**
     * Directs the user back to the Previous View
     */
    private void previousMenuView() throws SQLException {
        frame.getContentPane().removeAll();

        // Main Menu View
        if (source == SourceView.MAIN_MENU) {
            MainMenuView main = new MainMenuView(frame, bigConnection, currentAccount);
            main.display();
        }
        // Template Menu View
        else if (source == SourceView.TEMPLATE_MENU) {
            TemplateSelectMenuView templateSelect = new TemplateSelectMenuView(frame, bigConnection, currentAccount);
            templateSelect.display();
        }
        frame.revalidate();
        frame.repaint();
    }
}
