package views;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LeaderBoardView extends Menu {
    //these are just hardcoded values, will change once controllers are done
    String[] highscores = {"banana123", "67lover", "softwaredesignbiggestfan"};
    /**
     * This method is a constructor for the LeaderBoard view
     */
    public LeaderBoardView(JFrame existingFrame) {
        this.frame = existingFrame;
        JLabel title = new JLabel("LEADERBOARD");
        Font newFont = new Font("Arial", Font.BOLD, 30);
        title.setFont(newFont);
        title.setBounds(140,10,300,100);
        frame.add(title);
        createButtons();
        for (int i = 0; i < highscores.length; i++) {
            JPanel scorePanel = new JPanel();
            scorePanel.setBackground(Color.BLACK);
            JLabel scoreLabel = new JLabel((i+1) + ". " + highscores[i]);
            scoreLabel.setForeground(Color.WHITE);
            scorePanel.add(scoreLabel);
            scorePanel.setBounds(150,100 + i*75,200,50);
            frame.add(scorePanel);
        }
    }

    /**
     * This method creates buttons for the user to navigate between menus
     */
    public void createButtons(){
        //navigation to the settings menu
        JButton settingsButton = new JButton("Settings");
        settingsButton.setBounds(200, 325, 100, 25);
        settingsButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                frame.getContentPane().removeAll();
                SettingsView settingsView = new SettingsView(frame);
                settingsView.display();
                frame.revalidate();
                frame.repaint();
            }
        });
        frame.add(settingsButton);
        //navigation to the main menu
        JButton MainMenuButton = new JButton("Main Menu");
        MainMenuButton.setBounds(200, 365, 100, 25);
        MainMenuButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                frame.getContentPane().removeAll();

                // Open "Main Menu" using the existing frame
                MainMenuView mainMenu = new MainMenuView(frame);
                mainMenu.setupUI();

                frame.revalidate();
                frame.repaint();
            }
        });
        frame.add(MainMenuButton);
    }
}
