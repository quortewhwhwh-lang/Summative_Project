import java.net.URL;
import javax.sound.sampled.*;

public class SoundPlayer{
    Clip clip;

    public void play(String file){
        try {
            //Stop anything already playing first
            stop();
            //Gets the wav url
            URL url = SoundPlayer.class.getResource(file);
            clip = AudioSystem.getClip();
            clip.open(AudioSystem.getAudioInputStream(url));
            //Plays the audio
            clip.start();
        } catch (Exception e) {
            System.out.println("Error: " + e);
        }
    }

    public void stop(){
        if(clip != null){
            //Deletes the audio clip
            clip.close();
            clip.stop();
        }
    }
}