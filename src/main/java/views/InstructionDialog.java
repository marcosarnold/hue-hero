package views;

import javax.swing.*;
import java.awt.*;

/*
 * This class creates a JDialog for the user to read instructions on how to play
 */
public class InstructionDialog extends JDialog {
    /**
     * This method is a constructor for the SettingsDialog class
     * @param parent - the frame to create the JDialog on
     */
    public InstructionDialog(JFrame parent){
        super(parent, "Instructions", true);// modal dialog

        setSize(350, 350);
        setLocationRelativeTo(parent);
        setLayout(null);

        JLabel title = new JLabel("INSTRUCTIONS", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setBounds(0, 10, 350, 40);
        add(title);

        JLabel instr = new JLabel("<html>To play, first select a color from the color buttons at the bottom of the screen.<br> Next, click the cells with the corresponding number to fill them with the correct color.<br> If you would like an extra challenge, select competitive mode from the settings icon in the <br> upper right corner.");
        instr.setFont(new Font("Arial", Font.PLAIN, 15));
        instr.setBounds(5, 60, 350, 200);
        add(instr);

        JButton closeButton = new JButton("Close");
        closeButton.setBounds(115, 250, 120, 35);
        closeButton.addActionListener(e -> {dispose();});
        add(closeButton);
    }
}
