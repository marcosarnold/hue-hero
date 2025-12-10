package views;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class SettingsView extends Menu {
    /**
     * This method is the constructor for the SettingsView class
     */
    public SettingsView(JFrame existingFrame) {
        this.frame = existingFrame;
        JLabel title = new JLabel("SETTINGS");
        Font newFont = new Font("Arial", Font.BOLD, 30);
        title.setFont(newFont);
        title.setBounds(160,20,300,100);
        frame.add(title);
        JCheckBox competitiveSwitch = new JCheckBox("Competitive Mode");
        competitiveSwitch.setBounds(150, 100, 200, 30);
        frame.add(competitiveSwitch);
        JCheckBox musicSwitch = new JCheckBox("Music Mode");
        musicSwitch.setBounds(150, 150, 200, 30);
        frame.add(musicSwitch);
        JButton backtoMain = new JButton("Main Menu");
        backtoMain.setBounds(200, 350, 100, 25);
        backtoMain.addActionListener(e -> toMain());
        frame.add(backtoMain);
    }

    /**
     * this method directs the user back to the main menu
     */
    private void toMain(){
        frame.getContentPane().removeAll();
        MainMenuView main = new MainMenuView(frame);
        main.display();
        frame.revalidate();
        frame.repaint();
    }
}
