package main.java.views;

import javax.swing.*;
import java.awt.*;

public abstract class Menu {
    JFrame frame = new JFrame();
    /**
     * This method displays the window using Java Swing
     */
    public void display(){
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setBackground(new Color(181, 223, 202));
        frame.setSize(500,500);
        frame.setLayout(null);
        frame.setVisible(true);
    }
}
