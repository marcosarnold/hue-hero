package views;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Set;

import models.*;

/*
 * This class represents the "Leaderboard" Menu
 * Extends the Menu class and displays the current highest scoring users.
 */
public class LeaderBoardView extends Menu {
    String[] highscores;
    private final SourceView source;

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

        JLabel title = new JLabel("LEADERBOARD");
        Font newFont = new Font("Arial", Font.BOLD, 60);
        title.setFont(newFont);
        title.setBounds(0, 35, 500, 60);
        title.setHorizontalAlignment(JLabel.CENTER);
        frame.add(title);
        createButtons();
        highscores = new String[]{"banana123", "67lover", "softwaredesignbiggestfan"};
        for (int i = 0; i < highscores.length; i++) {
            JLabel scoreLabel = new JLabel((i+1) + ". " + highscores[i]);
            Font scoreFont = new Font("Arial", Font.PLAIN ,25);
            scoreLabel.setFont(scoreFont);
            scoreLabel.setForeground(Color.BLACK);
            scoreLabel.setBounds(0,125 + i*50,500,30);
            scoreLabel.setHorizontalAlignment(JLabel.CENTER);
            frame.add(scoreLabel);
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
