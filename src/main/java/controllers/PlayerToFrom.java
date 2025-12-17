package controllers;

import javazoom.jl.decoder.*;
import javazoom.jl.player.AudioDevice;
import javazoom.jl.player.FactoryRegistry;
import javazoom.jl.player.Player;

import java.io.InputStream;

/**
 * Player that should replace the play() function to slice audio into frames.
 */
public class PlayerToFrom extends Player {

    /**
     * Creates a Player but with the added function to play parts of an mp3
     * @param stream the InputStream containing the filepath
     * @throws JavaLayerException for any problems with the source jlayer library itself
     */
    public PlayerToFrom(InputStream stream) throws JavaLayerException {
        super(stream);
    }

    /**
     * Allows the user to play segments of an mp3
     * @param in the mp3 file
     * @param startFrame the starting frame of the audio
     * @param endFrame the ending frame of the audio
     * @return true if finished successfully
     * @throws JavaLayerException for any problems with the source jlayer library itself
     */
    public boolean play(InputStream in, int startFrame, int endFrame) throws JavaLayerException {
        if (startFrame < 0 || endFrame <= startFrame) {
            throw new IllegalArgumentException("Invalid frame range");
        }

        Bitstream bitstream = new Bitstream(in);
        Decoder decoder = new Decoder();
        AudioDevice audio = FactoryRegistry.systemRegistry().createAudioDevice();
        audio.open(decoder);
        int currentFrame = 0;
        boolean ret = true;

        try {
            while (currentFrame < startFrame) {
                Header h = bitstream.readFrame();
                if (h == null) {
                    return false;
                }
                bitstream.closeFrame();
                currentFrame++;
            }
            while (currentFrame < endFrame) {
                Header h = bitstream.readFrame();
                if (h == null) {
                    break;
                }
                SampleBuffer output = (SampleBuffer) decoder.decodeFrame(h, bitstream);
                audio.write(output.getBuffer(), 0, output.getBufferLength());
                bitstream.closeFrame();
                currentFrame++;
            }
        } catch (BitstreamException | DecoderException e) {
            throw new JavaLayerException("Playback error", e);
        } finally {
            audio.flush();
            audio.close();
            bitstream.close();
        }
        return ret;
    }
}
