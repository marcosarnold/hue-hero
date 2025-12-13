package views;

import javax.swing.*;
import java.awt.*;

public class SettingsDialog extends JDialog {

    public SettingsDialog(JFrame parent) {
        super(parent, "Settings", true); // modal dialog

        setSize(300, 250);
        setLocationRelativeTo(parent);
        setLayout(null);

        JLabel title = new JLabel("SETTINGS", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setBounds(0, 10, 300, 40);
        add(title);

        JCheckBox competitiveSwitch = new JCheckBox("Competitive Mode");
        competitiveSwitch.setBounds(50, 70, 200, 30);
        add(competitiveSwitch);

        JCheckBox musicSwitch = new JCheckBox("Music Mode");
        musicSwitch.setBounds(50, 110, 200, 30);
        add(musicSwitch);

        JButton closeButton = new JButton("Close");
        closeButton.setBounds(90, 160, 120, 35);
        closeButton.addActionListener(e -> dispose());
        add(closeButton);
    }
}
