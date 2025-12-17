package controllers;

import java.io.FileInputStream;
import java.io.IOException;

import javazoom.jl.decoder.JavaLayerException;
import models.AccountI;
import views.TemplateSelectMenuView;

import javax.swing.*;
import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;

/**
 * Class to generate an object that is able to play mp3s from a source directory
 */
public class MusicPlayer implements MusicPlayerI {
    private Thread thread;
    private ArrayList<File> songs;
    private JFrame frame;
    private int frameShift = 75;
    private Connection connection;
    private AccountI account;

    /**
     * Creates a music player, it is able to read the .mp3 files in the music folder
     * @param path the path to the directory containing the mp3 files
     * @param connection the connection curently on
     * @param account the account currently in use
     */
    public MusicPlayer(String path, Connection connection, AccountI account) {
        this.connection = connection;
        this.account = account;
        try {
            File directory = new File(path);
            this.songs = new ArrayList<>(Arrays.asList(directory.listFiles()));
            Collections.shuffle(songs);
        } catch (RuntimeException e) {
            e.printStackTrace();
        }
    }

    /**
     * Plays the mp3 from the filePath from frames k to m
     * @param filePath the filepath to the .mp3
     * @param k frame to start playing from
     * @param m frame to end playing
     */
    private void playMp3(String filePath, int k, int m) {
        try {
            FileInputStream fis = new FileInputStream(filePath);
            PlayerToFrom player = new PlayerToFrom(fis);
            player.play(fis, k, m);
            player.close();
        } catch (IOException | JavaLayerException e) {
            e.printStackTrace();
        }
    }

    /**
     * Plays the songs that are in the music directory in arbitrary order
     * @param bts button to go back (from the template screen)
     * @param jframe the jframe currently in use
     */
    public void playSongs(JButton bts, JFrame jframe) {
        this.frame = jframe;
        Runnable task = () -> {
            for (int i = 0; i < songs.size(); i++) {
                for (int j = 0; j < 0xfffffff; j += frameShift) {
                    playMp3(songs.get(i).getPath(), j, j + frameShift);
                    if (canAddListener(bts) == 0) {
                        thread.interrupt();
                    }
                }
                if (i == songs.size() - 1) {
                    i -= songs.size();
                }
            }
        };
        thread = new Thread(task);
        thread.start();
    }

    /**
     * temporary function that must be called for the button listener
     * @param bts the back button
     * @return 0 after execution
     */
    private int canAddListener(JButton bts) {
        bts.addActionListener(e -> {
            try {
                backToSelectListener();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        });
        return 0;
    }

    /**
     * Returns the user back to the select menu screen
     * @throws SQLException if templates from the database could not be accessed
     */
    private void backToSelectListener() throws SQLException {
        frame.getContentPane().removeAll();
        TemplateSelectMenuView select = new TemplateSelectMenuView(frame, connection, account);
        select.display();
        frame.revalidate();
        frame.repaint();
        this.stopMusic();
    }

    /**
     * Stops the music after the current segment has finished
     */
    public void stopMusic() {
        thread = null;
    }
}