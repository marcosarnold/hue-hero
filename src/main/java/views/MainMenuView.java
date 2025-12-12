package views;

import models.Account;
import models.AccountI;

import javax.swing.*;
import java.awt.Font;
import java.sql.Connection;
import java.sql.SQLException;

public class MainMenuView extends Menu {

    /**
     * Constructor for the MainMenuView class
     */
    public MainMenuView(JFrame frame, Connection connection, AccountI account) {
        super(frame, connection, account);
        setupUI();
    }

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
        templateSelectButton.addActionListener(e -> toTemplateSelect());

        JButton settingsButton = new JButton("Settings");
        settingsButton.setFont(new Font("Arial", Font.PLAIN, 20));
        settingsButton.setBounds(150, 270, 200, 50);
        frame.add(settingsButton);
        settingsButton.addActionListener(e -> toSettings());

        JButton leaderboardButton = new JButton("Leaderboard");
        leaderboardButton.setFont(new Font("Arial", Font.PLAIN, 20));
        leaderboardButton.setBounds(150, 340, 200, 50);
        frame.add(leaderboardButton);
        leaderboardButton.addActionListener(e -> toLeaderboard());
    }

    /**
     * This method directs the user to the Template Select Menu
     */
    private void toTemplateSelect(){
        frame.getContentPane().removeAll();
        TemplateSelectMenuView templateSelect = new TemplateSelectMenuView(frame, bigConnection, currentAccount);
        templateSelect.display();
        frame.revalidate();
        frame.repaint();
    }

    /**
     * This method directs the user to the Settings Menu
     */
    private void toSettings(){
        frame.getContentPane().removeAll();
        SettingsView settings = new SettingsView(frame, bigConnection, currentAccount, SourceView.MAIN_MENU);
        settings.display();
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
}

