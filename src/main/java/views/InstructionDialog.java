package views;

import javax.swing.*;
import java.awt.*;

public class InstructionDialog extends JDialog {

    /**
     * Creates and displays the Instructions dialog JPanel.
     */
    public InstructionDialog(JFrame parent) {
        super(parent, "Instructions", true);
        configureDialog(parent);

        JPanel contentPanel = createContentPanel();
        JScrollPane scrollPane = createScrollPane(contentPanel);
        add(scrollPane);

        addTitle(contentPanel);
        addHowToPlaySection(contentPanel);
        addCompetitiveModeSection(contentPanel);
        addFeaturesSection(contentPanel);
        addCloseButton(contentPanel);
    }


    private void configureDialog(JFrame parent) {
        setSize(450, 450);
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private JPanel createContentPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        return panel;
    }

    private JScrollPane createScrollPane(JPanel contentPanel) {
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(12);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        return scrollPane;
    }


    private void addTitle(JPanel panel) {
        JLabel title = new JLabel("INSTRUCTIONS");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createRigidArea(new Dimension(0, 25)));
    }

    private void addHowToPlaySection(JPanel panel) {
        addSectionTitle(panel, "How to Play");
        addSectionText(
                panel,
                "1. Select a color from the color buttons at the bottom.<br>" +
                        "2. Click the cells with the corresponding number to fill them.<br>" +
                        "3. Correctly fill all cells to complete the template."
        );
    }

    private void addCompetitiveModeSection(JPanel panel) {
        addSectionTitle(panel, "Competitive Mode");
        addSectionText(
                panel,
                "Enable competitive mode from the settings icon " +
                        "in the top-right corner.<br>" +
                        "Compete against other players and see leaderboard rankings."
        );
    }

    private void addFeaturesSection(JPanel panel) {
        addSectionTitle(panel, "Features");
        addSectionText(
                panel,
                "<b>Autofill:</b> Automatically completes the " +
                        "template. Using autofill will mark your score " +
                        "as invalid for competitive play.<br><br>" +
                        "<b>Zoom:</b> Zoom in and out to better view " +
                        "large templates.<br><br>" +
                        "<b>Arrow Keys:</b> When zoomed in, use the " +
                        "arrow keys to navigate around the template."
        );
    }


    private void addCloseButton(JPanel panel) {
        panel.add(Box.createRigidArea(new Dimension(0, 30)));

        JButton closeButton = new JButton("Close");
        closeButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        closeButton.setMaximumSize(new Dimension(140, 40));
        closeButton.setPreferredSize(new Dimension(140, 40));
        closeButton.setFont(new Font("Arial", Font.PLAIN, 16));
        closeButton.addActionListener(e -> dispose());

        panel.add(closeButton);
    }


    private void addSectionTitle(JPanel panel, String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 20));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
    }

    private void addSectionText(JPanel panel, String htmlText) {
        JLabel label = new JLabel(
                "<html><div style='width: 330px; text-align: " +
                        "center;'>" + htmlText + "</div></html>"
        );
        label.setFont(new Font("Arial", Font.PLAIN, 16));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
    }
}
