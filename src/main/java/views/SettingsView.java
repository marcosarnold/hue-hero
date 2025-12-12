package views;

import models.Account;
import models.AccountI;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.SQLException;

public class SettingsView extends Menu {
    private final SourceView source;

    /**
     * Constructor for the SettingsView class
     */
    public SettingsView(JFrame frame, Connection connection, AccountI account, SourceView source) {
        super(frame, connection, account);
        this.source = source;

        JLabel title = new JLabel("SETTINGS");
        Font newFont = new Font("Arial", Font.BOLD, 60);
        title.setFont(newFont);
        title.setHorizontalAlignment(JLabel.CENTER);
        title.setBounds(0,20,500,100);
        frame.add(title);

        JCheckBox competitiveSwitch = new JCheckBox("Competitive Mode");
        competitiveSwitch.setBounds(150, 150, 200, 30);
        frame.add(competitiveSwitch);

        JCheckBox musicSwitch = new JCheckBox("Music Mode");
        musicSwitch.setBounds(150, 200, 200, 30);
        frame.add(musicSwitch);

        JButton backtoMain = new JButton("Main Menu");
        backtoMain.setBounds(150, 300, 200, 50);
        backtoMain.setFont(new Font("Arial", Font.PLAIN, 20));
        backtoMain.addActionListener(e -> {
            try {
                previousMenuView();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        });
        frame.add(backtoMain);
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
            TemplateView template = new TemplateView(frame, bigConnection, currentAccount);
            template.display();
        }
        // Leaderboard Menu View
        else if (source == SourceView.SETTINGS_MENU) {
            LeaderBoardView leaderboard = new LeaderBoardView(frame, bigConnection, currentAccount, SourceView.SETTINGS_MENU);
            leaderboard.display();
        }
        frame.revalidate();
        frame.repaint();
    }
}