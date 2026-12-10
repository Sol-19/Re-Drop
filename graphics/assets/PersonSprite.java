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
Someone with "pushed" and "down" sprites (only Elowen) can also be knocked down and get up again.
 */
public class PersonSprite extends ImageView {
    private static final Duration BREATH_TIME = Duration.millis(500); // the same tempo as the player and the monsters
    private static final double FLIGHT_HEIGHT = 0.3; // how high they fly when they're thrown, as part of their height

    private final String name;
    private final Image[] frames;
    private final Timeline breathing = new Timeline(new KeyFrame(BREATH_TIME, e -> breathe()));
    private int current = 0;

    public PersonSprite(String name) {
        this.name = name;
        frames = new Image[] {
            Sprites.loadUnscaled("people/" + name + "/idle1"),
            Sprites.loadUnscaled("people/" + name + "/idle2")
        };
        setImage(frames[current]);
        setSmooth(false);
        setPreserveRatio(true);
        breathing.setCycleCount(Animation.INDEFINITE);
        breathing.play();
    }

    private void breathe() {
        current = (current + 1) % frames.length;
        setImage(frames[current]);
    }

    // Thrown distance across (negative is left), in the pushed sprite, then lands lying down.
    // Runs onLanded once they're on the ground; they stay there until getUp()
    public void knockDown(double distance, Runnable onLanded) {
        breathing.stop();
        showPose(Sprites.loadUnscaled("people/" + name + "/pushed"));
        Knockback.fly(this, distance, getFitHeight() * FLIGHT_HEIGHT, 0, () -> {
            setLayoutX(getLayoutX() + getTranslateX()); // the flight becomes their new place
            setTranslateX(0);
            showPose(Sprites.loadUnscaled("people/" + name + "/down"));
            onLanded.run();
        });
    }

    // Stands up where they are, breathing again
    public void getUp() {
        showPose(frames[current]);
        breathing.play();
    }

    // Each sprite has its own size: its pixels stay as big as before, its middle and feet stay where they were
    private void showPose(Image pose) {
        double pixel = getFitHeight() / getImage().getHeight();
        double middle = getLayoutX() + getLayoutBounds().getWidth() / 2;
        double feet = getLayoutY() + getFitHeight();
        setImage(pose);
        setFitHeight(pose.getHeight() * pixel);
        setLayoutX(middle - getLayoutBounds().getWidth() / 2);
        setLayoutY(feet - getFitHeight());
    }
}
