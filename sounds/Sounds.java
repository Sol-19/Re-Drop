package sounds;

import java.util.HashMap;
import java.util.Map;
import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

/*
Summary:
Plays the sounds in this folder. Effects: Sounds.play("attack/Dagger").
Music: Sounds.playMusic("battle") loops it until another track or stopMusic().
 */
public class Sounds {
    private static final double MUSIC_VOLUME = 0.5;
    private static final Map<String, AudioClip> effects = new HashMap<>();
    private static MediaPlayer music;
    private static String musicName = "";

    private Sounds() {
    }

    public static void play(String name) {
        effects.computeIfAbsent(name, n -> new AudioClip(url("sfx/" + n + ".wav"))).play();
    }

    public static void play(String name, double rate) {
        effects.computeIfAbsent(name, n -> new AudioClip(url("sfx/" + n + ".wav"))).play(1.0, 0.0, rate, 0.0, 0);
    }

    public static void playMusic(String name) {
        if (name.equals(musicName)) {
            return;
        }
        stopMusic();
        music = new MediaPlayer(new Media(url("music/" + name + ".mp3")));
        music.setCycleCount(MediaPlayer.INDEFINITE);
        music.setVolume(MUSIC_VOLUME);
        music.play();
        musicName = name;
    }

    public static void stopMusic() {
        if (music != null) {
            music.dispose();
            music = null;
        }
        musicName = "";
    }

    public static void restartMusic() {
        if (music != null) {
            music.seek(Duration.ZERO);
        }
    }

    private static String url(String path) {
        return Sounds.class.getResource("/sounds/" + path).toExternalForm(); // works from the project folder and from the jar
    }
}
