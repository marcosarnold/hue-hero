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
        JButton backtoMain = new JButton("Main Menu");
        backtoMain.setBounds(200, 350, 100, 25);
        backtoMain.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                frame.getContentPane().removeAll();

                // Open "Main Menu" using the existing frame
                MainMenuView mainMenu = new MainMenuView(frame);
                mainMenu.setupUI();

                frame.revalidate();
                frame.repaint();
            }
        });
        frame.add(backtoMain);
    }
}
