package views;

import controllers.TemplatesListController;
import models.AccountI;
import models.TemplateI;
import models.TemplateDifficulty;


import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.SQLException;

/*
 * This class represents the "Template Select" Menu
 * Extends the Menu class and provides template options for the user to choose from.
 */
public class TemplateSelectMenuView extends Menu {

    /**
     * This method is a constructor for the Template Select Menu View class
     * @param frame- the GUI frame to render the template on
     * @param connection - the connection to the SQL database
     * @param account - the current account the user is logged in with
     * @throws SQLException
     */
    public TemplateSelectMenuView(JFrame frame, Connection connection, AccountI account) throws SQLException {
        super(frame, connection, account);
        setupUI(connection);  // build specific UI for this menu
    }
    /**
     *  Sets up Java Swing components for the "Template Select" Menu
     *  Adds the Title, back button, and template options.
     */
    private void setupUI(Connection connection) throws SQLException {
        TemplatesListController controller = new TemplatesListController(connection);
        TemplateI[] templates = controller.getTemplates();

        JLabel title = new JLabel("TEMPLATES");
        title.setFont(new Font("Arial", Font.BOLD, 60));
        title.setBounds(50, 10, 400, 150);
        title.setHorizontalAlignment(JLabel.CENTER);
        frame.add(title);

        ImageIcon arrowIconOG = new ImageIcon("assets/arrow.png");
        Image arrow = arrowIconOG.getImage().getScaledInstance(75, 30, Image.SCALE_SMOOTH);
        ImageIcon arrowIcon = new ImageIcon(arrow);

        JButton backToSelectButton = new JButton(arrowIcon);
        backToSelectButton.setFocusPainted(false);
        backToSelectButton.setBorderPainted(false);
        backToSelectButton.setContentAreaFilled(false);

        backToSelectButton.setBounds(15, 15, 75, 30);
        frame.add(backToSelectButton);
        backToSelectButton.addActionListener(e -> toMainMenu());

        addSettingsButton();
        addTemplateScrollPane(templates);

        frame.revalidate();
        frame.repaint();
    }

    /**
     * Creates a single template tile panel with icon and difficulty badge.
     *
     * @param template The template object to display
     * @param green The background color for the tile panel
     * @return A JPanel representing one template tile
     */
    private JPanel createTemplateTile(TemplateI template, Color green) {
        // Load icon
        String templateName = template.getName().toLowerCase().trim();
        ImageIcon image = new ImageIcon("assets/templates/" + templateName + ".png");
        Image scaledImage = image.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH);
        ImageIcon scaledIcon = new ImageIcon(scaledImage);

        // Create the main tile panel
        JPanel templateTile = new JPanel();
        templateTile.setLayout(new BoxLayout(templateTile, BoxLayout.Y_AXIS));
        templateTile.setBackground(green);
        templateTile.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        templateTile.setOpaque(true);

        // Add the icon to the tile
        JLabel iconLabel = new JLabel(scaledIcon);
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        iconLabel.setOpaque(false);

        // Create the difficulty badge panel
        Color badgeColor = getDifficultyColor(template.getDifficulty());
        DifficultyPanel badge = new DifficultyPanel(
                getDifficultyColor(template.getDifficulty()),
                template.getDifficulty().name() // display text: EASY, MEDIUM, HARD
        );
        badge.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Assemble components into the tile
        templateTile.add(Box.createVerticalStrut(10)); // spacing at top
        templateTile.add(iconLabel);
        templateTile.add(Box.createVerticalStrut(6)); // spacing between icon and badge
        templateTile.add(badge);
        templateTile.add(Box.createVerticalStrut(6)); // spacing at bottom

        // Add mouse listeners for click and hover effects
        templateTile.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                try {
                    toTemplate(template);
                } catch (SQLException ex) {
                    throw new RuntimeException(ex);
                }
            }

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                templateTile.setBackground(new Color(180, 142, 174));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                templateTile.setBackground(green);
            }
        });

        return templateTile;
    }

    /**
     * Adds a scrollable panel containing all template tiles.
     *
     * @param templates Array of templates to display
     */
    private void addTemplateScrollPane(TemplateI[] templates) {
        Color bgGreen = new Color(180, 142, 174);

        // Create main panel that will hold all template tiles
        JPanel templatesPanel = new JPanel(null);
        templatesPanel.setBackground(bgGreen);
        templatesPanel.setOpaque(true);

        int x = 35;
        int y = 0;
        int maxY = 0;

        // Loop through all templates and add them to the panel
        for (TemplateI template : templates) {
            JPanel tile = createTemplateTile(template, bgGreen);
            tile.setBounds(x, y, 100, 130);
            templatesPanel.add(tile);

            x += 110;
            if (x + 100 > 500) { // if beyond JPanel width, wrap to new row
                x = 35;
                y += 150;
            }
            maxY = Math.max(maxY, y + 130);
        }

        // Set preferred size of panel based on content
        templatesPanel.setPreferredSize(new Dimension(500, maxY + 20));

        // Add panel to scroll pane
        JScrollPane scrollPane = new JScrollPane(templatesPanel);
        scrollPane.setBounds(0, 160, 500, 340);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        scrollPane.getViewport().setBackground(bgGreen);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);

        frame.add(scrollPane);
    }

    /**
     * Maps TemplateDifficulty to a specific color for the badge.
     *
     * @param difficulty The template difficulty
     * @return Color associated with the difficulty
     */
    private Color getDifficultyColor(TemplateDifficulty difficulty) {
        switch (difficulty) {
            case EASY:
                return new Color(120, 200, 120); // Green
            case MEDIUM:
                return new Color(240, 200, 80);  // Yellow
            case HARD:
                return new Color(220, 90, 90);   // Red
            default:
                return Color.GRAY;
        }
    }

    /**
     * This method directs the user to the Main Menu View
     */
    private void toMainMenu(){
        frame.getContentPane().removeAll();
        MainMenuView mainMenuView = new MainMenuView(frame, bigConnection, currentAccount);
        mainMenuView.display();
        frame.revalidate();
        frame.repaint();
    }

    /**
     * This method directs the user to the Template View
     */
    private void toTemplate(TemplateI template) throws SQLException {
        frame.getContentPane().removeAll();
        TemplateView view = new TemplateView(frame, bigConnection, currentAccount, template);
        view.display();
        frame.revalidate();
        frame.repaint();
    }

    /**
     * Adds a small settings button to the top right corner
     */
    private void addSettingsButton() {
        JButton settingsButton = new JButton("⚙");
        settingsButton.setFont(new Font("Arial", Font.PLAIN, 18));
        settingsButton.setBounds(440, 10, 40, 40);
        settingsButton.setFocusPainted(false);

        settingsButton.addActionListener(e -> {
            SettingsDialog dialog = null;
            try {
                dialog = new SettingsDialog(frame, currentAccount, bigConnection);
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
            dialog.setVisible(true);
        });

        frame.add(settingsButton);
    }
}