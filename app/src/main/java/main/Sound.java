package main;

import java.net.URL;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;

public class Sound {
    
    Clip clip;
    FloatControl fc;

    // store the file path of the sound files (nanti di res/sound/test.wav)
    URL soundURL[] = new URL[30];

    public Sound() {

        this.soundURL[0] = getClass().getResource("/sound/map1_sound.wav");
        this.soundURL[1] = getClass().getResource("/sound/order_success.wav");
        this.soundURL[2] = getClass().getResource("/sound/order_fail.wav");
        this.soundURL[3] = getClass().getResource("/sound/chopping.wav");
        this.soundURL[4] = getClass().getResource("/sound/cooking.wav");
        this.soundURL[5] = getClass().getResource("/sound/washing.wav");
        this.soundURL[6] = getClass().getResource("/sound/trash.wav");
        this.soundURL[7] = getClass().getResource("/sound/general_gameover.wav");
        this.soundURL[8] = getClass().getResource("/sound/title_sound.wav");

    }

    public void setFile(int i) {

        try {

            // format to open audio file in java
            AudioInputStream ais = AudioSystem.getAudioInputStream(soundURL[i]);
            this.clip = AudioSystem.getClip();
            this.clip.open(ais);
            this.fc = (FloatControl)clip.getControl(FloatControl.Type.MASTER_GAIN);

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
        if (this.clip != null) {
            this.clip.stop();
        }
    }

    public void setVolume(float volume) {
        if (fc != null && volume > -80f && volume < 6f) {
             fc.setValue(volume);
        }
    }
}
