package graphics.assets;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

/*
Summary:
Someone the player meets, like Elowen or the knight. They breathe between two frames and face left.
The sprites are in the people folder, cut right at the feet. Example: new PersonSprite("elowen")
 */
public class PersonSprite extends ImageView {
    private static final Duration BREATH_TIME = Duration.millis(500); // the same tempo as the player and the monsters

    private final Image[] frames;
    private int current = 0;

    public PersonSprite(String name) {
        frames = new Image[] {
            Sprites.loadUnscaled("people/" + name + "/idle1"),
            Sprites.loadUnscaled("people/" + name + "/idle2")
        };
        setImage(frames[current]);
        setSmooth(false);
        setPreserveRatio(true);
        Timeline breathing = new Timeline(new KeyFrame(BREATH_TIME, e -> breathe()));
        breathing.setCycleCount(Animation.INDEFINITE);
        breathing.play();
    }

    private void breathe() {
        current = (current + 1) % frames.length;
        setImage(frames[current]);
    }
}
