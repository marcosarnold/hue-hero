package test.java;

import controllers.MusicPlayer;
import models.Account;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.SQLException;

class MusicPlayerTest {

    @Test
    void playSongs() {
        if (GraphicsEnvironment.isHeadless()) return;
        Assertions.assertDoesNotThrow(() -> {
            Connection c = controllers.ConnectionFactory.getConnection();
            MusicPlayer player = new MusicPlayer("src/test/resources/music", c, new Account("test"));
            player.playSongs(new JButton(), new JFrame());
            Thread.sleep(10000);
        });
    }

    @Test
    void stopMusic() throws SQLException {
        if (GraphicsEnvironment.isHeadless()) return;
        Connection c = controllers.ConnectionFactory.getConnection();
        MusicPlayer player = new MusicPlayer("src/test/resources/music", c, new Account("test"));
        player.playSongs(new JButton(), new JFrame());
        Assertions.assertDoesNotThrow(player::stopMusic);
    }
}