package main;

import java.net.URL;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

public class Sound {
    
    Clip clip;

    // store the file path of the sound files (nanti di res/sound/test.wav)
    URL soundURL[] = new URL[30];

    public Sound() {

        this.soundURL[0] = getClass().getResource("/sound/map1_sound.wav");
        this.soundURL[1] = getClass().getResource("/sound/testing.wav");
        this.soundURL[2] = getClass().getResource("/sound/testing.wav");
        this.soundURL[3] = getClass().getResource("/sound/testing.wav");

    }

    public void setFile(int i) {

        try {

            // format to open audio file in java
            AudioInputStream ais = AudioSystem.getAudioInputStream(soundURL[i]);
            this.clip = AudioSystem.getClip();
            this.clip.open(ais);


        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void play() {
        this.clip.start();
    }

    public void loop() {
        this.clip.loop(Clip.LOOP_CONTINUOUSLY);
    }

    public void stop() {
        this.clip.stop();
    }
}
