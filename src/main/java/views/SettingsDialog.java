package views;

import javax.print.attribute.standard.JobMessageFromOperator;
import javax.swing.*;
import java.awt.*;
import controllers.SettingsController;
import models.AccountI;

import java.sql.Connection;
import java.sql.SQLException;

/*
 * This class creates a JDialog for the user to set their preferred settings
 */
public class SettingsDialog extends JDialog {
    private SettingsController controller;

    /**
     * This method is a constructor for the SettingsDialog class
     * @param parent - the frame to create the JDialog on
     * @param account - the account the user has currently signed in as
     * @param connection - the connection to the MySQL database
     */
    public SettingsDialog(JFrame parent, AccountI account, Connection connection) throws SQLException {
        super(parent, "Settings", true);// modal dialog
        controller = new SettingsController(connection, account);

        setSize(300, 250);
        setLocationRelativeTo(parent);
        setLayout(null);

        JLabel title = new JLabel("SETTINGS", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setBounds(0, 10, 300, 40);
        add(title);

        JCheckBox competitiveSwitch = new JCheckBox("Competitive Mode");
        competitiveSwitch.setBounds(50, 70, 200, 30);
        competitiveSwitch.setSelected(controller.getStopwatchIsEnabled());
        add(competitiveSwitch);

        JCheckBox musicSwitch = new JCheckBox("Music Mode");
        musicSwitch.setBounds(50, 110, 200, 30);
        musicSwitch.setSelected(controller.getMusicIsEnabled());
        add(musicSwitch);

        JButton closeButton = new JButton("Close");
        closeButton.setBounds(90, 160, 120, 35);
        closeButton.addActionListener(e -> {
            try {
                saveSettings(competitiveSwitch, musicSwitch);
            } catch (SQLException error) {
                JOptionPane.showMessageDialog(parent, "Database error! Could not save settings!", "Error", JOptionPane.ERROR_MESSAGE);
            }
            dispose();});
        add(closeButton);
    }

    /**
     * This method saves the user's selected settings so they can be used during the game
     * @param competitive: the JCheckBox for the competitive mode setting
     * @param music: the JCheckBox for the music mode setting
     */
    private void saveSettings(JCheckBox competitive, JCheckBox music) throws SQLException {
        // controller.setStopwatchIsEnabled(competitive.isSelected());
        // controller.setMusicIsEnabled(music.isSelected());
        controller.setSettings(competitive.isSelected(), music.isSelected());
    }
}
