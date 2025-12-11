package views;

import models.AccountI;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.SQLException;

public class TemplateSelectMenuView extends Menu {

    public TemplateSelectMenuView(JFrame frame, Connection connection, AccountI account) {
        super(frame, connection, account);
        setupUI();  // build specific UI for this menu
    }

    private void setupUI(){
        JLabel title = new JLabel("TEMPLATES");
        title.setFont(new Font("Arial", Font.BOLD, 60));
        title.setBounds(50, 10, 400, 150);
        title.setHorizontalAlignment(JLabel.CENTER);
        frame.add(title);

        // Load image
        ImageIcon original = new ImageIcon("assets/heart.png");

        // Choose size you want (change these)
        int newW = 150;   // width
        int newH = 150;   // height

        // Resize icon
        java.awt.Image scaledImg = original.getImage().getScaledInstance(newW, newH, java.awt.Image.SCALE_SMOOTH);
        ImageIcon heartImage = new ImageIcon(scaledImg);

        JLabel heartTemplate = new JLabel(heartImage);

        int frameW = frame.getWidth();
        int frameH = frame.getHeight();

        // Center it
        int centerX = (frameW - newW) / 2;
        int centerY = (frameH - newH) / 2;

        // Optional offsets
        int offsetX = -80;
        int offsetY = -10;

        heartTemplate.setBounds(centerX + offsetX, centerY + offsetY, newW, newH);

        // Make clickable
        heartTemplate.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseReleased(java.awt.event.MouseEvent e) {
                System.out.println("Heart template clicked!");

                // Clear current frame contents
                frame.getContentPane().removeAll();

                // Open TemplateView using the same frame
                TemplateView templateView = null;
                try {
                    templateView = new TemplateView(frame, bigConnection, currentAccount);
                } catch (SQLException ex) {
                    throw new RuntimeException(ex);
                } // if setupUI is public in TemplateView

                frame.revalidate();
                frame.repaint();
            }
        });

        frame.add(heartTemplate);
        frame.repaint();
    }
}
