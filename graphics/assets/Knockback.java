package graphics.assets;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Node;
import javafx.util.Duration;

/*
Summary:
Throws a sprite through the air in an arc, like after a hard hit. Used for the player and for Elowen.
It only moves the sprite (its translation); whoever throws it puts it in its new place after it lands.
 */
public class Knockback {
    private static final Duration FLIGHT_TIME = Duration.seconds(0.5);

    private Knockback() {
        // only has a static method, never created
    }

    // Moves the sprite distance across (negative is left), up by height and back down to landY, then runs onLanded
    public static void fly(Node sprite, double distance, double height, double landY, Runnable onLanded) {
        Timeline flight = new Timeline(
            new KeyFrame(FLIGHT_TIME.divide(2),
                new KeyValue(sprite.translateYProperty(), -height, Interpolator.EASE_OUT)), // slows down at the top
            new KeyFrame(FLIGHT_TIME,
                new KeyValue(sprite.translateXProperty(), distance, Interpolator.LINEAR),
                new KeyValue(sprite.translateYProperty(), landY, Interpolator.EASE_IN))     // speeds up as it falls
        );
        flight.setOnFinished(e -> onLanded.run());
        flight.play();
    }
}
