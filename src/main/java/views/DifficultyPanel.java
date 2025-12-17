package views;

import javax.swing.*;
import java.awt.*;

/*
 * This class creates a JPanel to display Template difficulty in TemplateSelectMenuView class.
 * Template difficulty levels include:"EASY", "MEDIUM", "HARD"
 */
class DifficultyPanel extends JPanel {
    private final Color color; // Background color of badge
    private final String text; // Difficulty level rating

    /**
     * Constructs a new RoundedTemplateDifficulty badge.
     *
     * @param color the background color of the badge, represents difficulty
     * @param text  the difficulty level ratings inside the badge
     */
    public DifficultyPanel(Color color, String text) {
        this.color = color;
        this.text = text;
        setOpaque(false);
        setPreferredSize(new Dimension(50, 20)); // Width and height of badge
    }

    /**
     * Paints the rounded badge and the text inside.
     *
     * @param g the Graphics object used for painting
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // good practice
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw rounded rectangle
        g2.setColor(color);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

        // Draw the difficulty level text centered inside the badge
        g2.setColor(Color.BLACK);
        g2.setFont(new Font("Arial", Font.BOLD, 12));
        FontMetrics fm = g2.getFontMetrics();
        int textWidth = fm.stringWidth(text);
        int textHeight = fm.getAscent();

        // Calculate coordinates to center the text
        int x = (getWidth() - textWidth) / 2;
        int y = (getHeight() + textHeight) / 2 - 2;
        g2.drawString(text, x, y);

        g2.dispose();
    }
}
