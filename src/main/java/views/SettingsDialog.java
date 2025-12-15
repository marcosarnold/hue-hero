package views;

import javax.swing.*;
import java.awt.*;
import java.util.prefs.Preferences;

public class SettingsDialog extends JDialog {
    private Preferences prefs;

    public SettingsDialog(JFrame parent, String username) {
        super(parent, "Settings", true);// modal dialog
        prefs = Preferences.userRoot().node(this.getClass().getName() + username);

        setSize(300, 250);
        setLocationRelativeTo(parent);
        setLayout(null);

        JLabel title = new JLabel("SETTINGS", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setBounds(0, 10, 300, 40);
        add(title);

        JCheckBox competitiveSwitch = new JCheckBox("Competitive Mode");
        competitiveSwitch.setBounds(50, 70, 200, 30);
        competitiveSwitch.setSelected(prefs.getBoolean("competitiveMode", false));
        add(competitiveSwitch);

        JCheckBox musicSwitch = new JCheckBox("Music Mode");
        musicSwitch.setBounds(50, 110, 200, 30);
        musicSwitch.setSelected(prefs.getBoolean("musicMode", false));
        add(musicSwitch);

        JButton closeButton = new JButton("Close");
        closeButton.setBounds(90, 160, 120, 35);
        closeButton.addActionListener(e -> {
            saveSettings(competitiveSwitch, musicSwitch);
            dispose();});
        add(closeButton);
    }
    private void saveSettings(JCheckBox competitive, JCheckBox music) {
        prefs.putBoolean("competitiveMode", competitive.isSelected());
        prefs.putBoolean("musicMode", music.isSelected());
    }
}
