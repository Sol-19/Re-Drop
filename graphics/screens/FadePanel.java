package graphics.screens;

import javafx.animation.FadeTransition;
import javafx.scene.layout.Region;
import javafx.util.Duration;

/*
Summary:
A black cover for changing what's on the screen. Put it on top of everything else.
Nothing under it can be clicked while it fades.
 */
public class FadePanel extends Region {
    private static final Duration FADE_TIME = Duration.seconds(0.5);
    private static final Duration LAST_FADE_TIME = Duration.seconds(2);

    public FadePanel() {
        setStyle("-fx-background-color: black;");
        setVisible(false);
    }

    // Fades to black, runs whenBlack while nothing can be seen, then fades back in
    public void fade(Runnable whenBlack) {
        FadeTransition fadeOut = new FadeTransition(FADE_TIME, this);
        fadeOut.setFromValue(0);
        fadeOut.setToValue(1);

        FadeTransition fadeIn = new FadeTransition(FADE_TIME, this);
        fadeIn.setFromValue(1);
        fadeIn.setToValue(0);

        fadeOut.setOnFinished(e -> {
            whenBlack.run();
            fadeIn.play();
        });
        fadeIn.setOnFinished(e -> setVisible(false));

        setOpacity(0);
        setVisible(true);
        requestFocus(); // so a text box can't be typed in during the fade
        fadeOut.play();
    }

    // Waits, then slowly fades to black and stays black. whenBlack runs once it's fully black
    public void fadeForever(Duration wait, Runnable whenBlack) {
        FadeTransition fadeOut = new FadeTransition(LAST_FADE_TIME, this);
        fadeOut.setFromValue(0);
        fadeOut.setToValue(1);
        fadeOut.setDelay(wait);
        fadeOut.setOnFinished(e -> whenBlack.run());

        setOpacity(0);
        setVisible(true); // counts as fading from now on, even while it waits
        fadeOut.play();
    }

    public boolean isFading() {
        return isVisible();
    }
}
