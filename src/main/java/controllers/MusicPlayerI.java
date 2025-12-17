package controllers;

import javax.swing.*;

/**
 * Class to generate an object that is able to play mp3s from a source directory
 */
public interface MusicPlayerI {
    /**
     * Plays the songs that are in the music directory in arbitrary order
     * @param bts button to go back (from the template screen)
     * @param jframe the frame currently in use
     */
    void playSongs(JButton bts, JFrame jframe);

    /**
     * Stops the music after the current segment has finished
     */
    void stopMusic();
}
