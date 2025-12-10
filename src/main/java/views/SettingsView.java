package main.java.views;

import javax.swing.*;
import java.awt.*;

public class SettingsView extends Menu {
    /**
     * This method is the constructor for the SettingsView class
     */
    public SettingsView(){
        JLabel title = new JLabel("SETTINGS");
        Font newFont = new Font("Arial", Font.BOLD, 30);
        title.setFont(newFont);
        title.setBounds(160,20,300,100);
        frame.add(title);
        JCheckBox competitiveSwitch = new JCheckBox("Competitive Mode");
        competitiveSwitch.setBounds(150, 100, 200, 30);
        frame.add(competitiveSwitch);
        JButton backtoMain = new JButton("Main Menu");
        backtoMain.setBounds(200, 350, 100, 25);
        frame.add(backtoMain);
    }
}
