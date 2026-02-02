package main;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import java.net.URL;

public class Sound {
    Clip clip;
    static URL[] soundURL;
    FloatControl fc;

    public Sound() {

        if (soundURL == null) {
            soundURL = new URL[30];
            soundURL[0] = getClass().getResource("/sounds/chessSoundv2.wav");
        }

    }

    public void setFile(int i) {
        try {
            AudioInputStream ais = AudioSystem.getAudioInputStream(soundURL[i]);
            clip = AudioSystem.getClip();
            clip.open(ais);
            fc = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public void play() {
        clip.start();
    }

    public void loop() {
        clip.loop(Clip.LOOP_CONTINUOUSLY);
    }

    public void stop() {
        clip.stop();
    }

    public void setVolume(float percentage) {
        percentage = Math.clamp(percentage,0.0f,1.0f);

        float gain = (float) (20.0 * Math.log10(percentage));

        gain = Math.min(gain, fc.getMaximum());

        fc.setValue(gain);
    }
}
