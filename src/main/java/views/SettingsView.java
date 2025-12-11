package views;

import models.Account;
import models.AccountI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;

public class SettingsView extends Menu {
    /**
     * This method is the constructor for the SettingsView class
     */
    public SettingsView(JFrame frame, Connection connection, AccountI account) {
        super(frame, connection, account);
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
        backtoMain.addActionListener(e -> toMain());
        frame.add(backtoMain);
    }

    /**
     * this method directs the user back to the main menu
     */
    private void toMain(){
        frame.getContentPane().removeAll();
        MainMenuView main = new MainMenuView(frame, bigConnection, currentAccount);
        main.display();
        frame.revalidate();
        frame.repaint();
    }
}
