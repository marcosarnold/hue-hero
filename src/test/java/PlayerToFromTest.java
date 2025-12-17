import controllers.PlayerToFrom;
import javazoom.jl.decoder.JavaLayerException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
class PlayerToFromTest {

    @Test
    void play() throws FileNotFoundException, JavaLayerException {
        FileInputStream fis = new FileInputStream("src/test/resources/music/test_audio.mp3");
        PlayerToFrom player = new PlayerToFrom(fis);
        Assertions.assertThrows(IllegalArgumentException.class, () -> player.play(fis, 0, 0));
        Assertions.assertThrows(IllegalArgumentException.class, () -> player.play(fis, 10, -10));
        Assertions.assertThrows(IllegalArgumentException.class, () -> player.play(fis, Integer.MAX_VALUE, Integer.MIN_VALUE));
        Assertions.assertDoesNotThrow(() -> player.play(fis, 0, 10));

        FileInputStream fis2 = new FileInputStream("src/test/resources/music/doesntwork.mp2");
        PlayerToFrom player2 = new PlayerToFrom(fis2);
        Assertions.assertThrows(JavaLayerException.class, () -> player2.play(fis, 0, 10));

        FileInputStream fis3 = new FileInputStream("assets/templates/Apple.png");
        PlayerToFrom player3 = new PlayerToFrom(fis3);
        Assertions.assertThrows(JavaLayerException.class, () -> player3.play(fis, 0, 10));
    }
}