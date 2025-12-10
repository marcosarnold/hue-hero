package main.java.views;

import javax.swing.*;
import java.awt.Font;

public class MainMenuView extends Menu {

    public MainMenuView(JFrame existingFrame) {
        this.frame = existingFrame;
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

        templateSelectButton.addActionListener(e -> {
            frame.getContentPane().removeAll();
            TemplateSelectMenuView templateMenu = new TemplateSelectMenuView(frame);
            templateMenu.display();
            frame.revalidate();
            frame.repaint();
        });

        JButton settingsButton = new JButton("Settings");
        settingsButton.setFont(new Font("Arial", Font.PLAIN, 20));
        settingsButton.setBounds(150, 270, 200, 50);
        frame.add(settingsButton);

        JButton leaderboardButton = new JButton("Leaderboard");
        leaderboardButton.setFont(new Font("Arial", Font.PLAIN, 20));
        leaderboardButton.setBounds(150, 340, 200, 50);
        frame.add(leaderboardButton);
    }
}

