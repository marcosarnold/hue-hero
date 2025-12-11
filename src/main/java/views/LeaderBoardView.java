package views;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.SQLException;

import controllers.*;
import models.*;

public class LeaderBoardView extends Menu {
    String[] highscores;
    //LeaderboardControllerI lbcontroller;
    /**
     * This method is a constructor for the LeaderBoard view
     */
    public LeaderBoardView(JFrame frame, Connection connection, AccountI account) {
        super(frame, connection, account);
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
     * This method creates buttons for the user to navigate between menus
     */
    public void createButtons(){
        //navigation to the settings menu
        JButton settingsButton = new JButton("Settings");
        settingsButton.setBounds(150, 300, 200, 50);
        settingsButton.setFont(new Font("Arial", Font.PLAIN, 20));
        settingsButton.addActionListener(e -> toSettings());
        frame.add(settingsButton);
        //navigation to the main menu
        JButton MainMenuButton = new JButton("Main Menu");
        MainMenuButton.setBounds(150, 360, 200, 50);
        MainMenuButton.setFont(new Font("Arial", Font.PLAIN, 20));
        MainMenuButton.addActionListener(e -> toMain());
        frame.add(MainMenuButton);
    }

    /**
     * This method directs the user to the settings menu
     */
    private void toSettings(){
        frame.getContentPane().removeAll();
        SettingsView settingsView = new SettingsView(frame, bigConnection, currentAccount);
        settingsView.display();
        frame.revalidate();
        frame.repaint();
    }

    /**
     * This method directs the user to the main menu
     */
    private void toMain(){
        frame.getContentPane().removeAll();
        MainMenuView main = new MainMenuView(frame, bigConnection, currentAccount);
        main.display();
        frame.revalidate();
        frame.repaint();
    }
}
