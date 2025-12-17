package views;

import models.AccountI;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;

public abstract class Menu {
    AccountI currentAccount;
    Connection bigConnection;
    JFrame frame;
    public Menu(JFrame frame, Connection connection, AccountI account) {
        this.frame = frame;
        this.bigConnection = connection;
        this.currentAccount = account;
    }
    /**
     * This method displays the window using Java Swing
     */
    public void display(){
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.getContentPane().setBackground(new Color(181, 223, 202));
        frame.setSize(500,500);
        frame.setLayout(null);
        frame.setVisible(true);
    }
}
