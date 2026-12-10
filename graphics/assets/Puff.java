package graphics.assets;

import javafx.animation.FadeTransition;
import javafx.geometry.Bounds;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

/*
Summary:
A picture that shows over someone for a moment and fades away, like the smoke when Elowen leaves.
It's drawn with pixels as big as theirs. Example: puff.play(Puff.SMOKE, elowen)
 */
public class Puff extends ImageView {
    public static final Image SMOKE = Sprites.loadUnscaled("people/elowen/smoke");
    public static final Image SPARKLE = Sprites.loadUnscaled("people/elowen/sparkle");
    private static final Duration FADE_TIME = Duration.seconds(0.6);

    private final FadeTransition fade = new FadeTransition(FADE_TIME, this);

    public Puff() {
        setSmooth(false); // keeps the pixel art sharp
        setPreserveRatio(true);
        setMouseTransparent(true);
        setVisible(false);
        fade.setFromValue(1);
        fade.setToValue(0);
        fade.setOnFinished(e -> setVisible(false));
    }

    // Shows the picture over the middle of someone's sprite, then fades it out
    public void play(Image picture, ImageView person) {
        setImage(picture);
        double pixel = person.getFitHeight() / person.getImage().getHeight();
        setFitHeight(picture.getHeight() * pixel);
        Bounds body = person.getBoundsInParent();
        relocate(body.getCenterX() - picture.getWidth() * pixel / 2, body.getCenterY() - getFitHeight() / 2);
        setVisible(true);
        fade.playFromStart();
    }

    // True right after play(), before the first frame of it is drawn
    public boolean isStarting() {
        return isVisible() && fade.getCurrentTime().equals(Duration.ZERO);
    }

    public void stop() {
        fade.stop();
        setVisible(false);
    }
}
