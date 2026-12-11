package graphics.assets;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Node;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import sounds.Sounds;

/*
Summary:
A pulsing gold glow around something new, like the Omnis book or the backpack. It plays a chime when it starts.
 */
public class Shine {
    private static final double SPREAD = 0.5; // how solid the glow is near the picture, from 0 to 1
    private static final Duration GROW_TIME = Duration.millis(700); // from smallest to biggest
    private static final String SOUND = "new-entry";

    private final Node target;
    private final DropShadow glow;
    private final Timeline pulse;

    // The glow's radius goes from minRadius to maxRadius and back
    public Shine(Node target, double minRadius, double maxRadius) {
        this.target = target;
        glow = new DropShadow(BlurType.GAUSSIAN, Color.GOLD, minRadius, SPREAD, 0, 0);
        pulse = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(glow.radiusProperty(), minRadius)),
                new KeyFrame(GROW_TIME, new KeyValue(glow.radiusProperty(), maxRadius)));
        pulse.setAutoReverse(true);
        pulse.setCycleCount(Animation.INDEFINITE);
    }

    public void start() {
        target.setEffect(glow);
        pulse.play();
        Sounds.play(SOUND);
    }

    public void stop() {
        pulse.stop();
        target.setEffect(null);
    }
}
