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

    public boolean isFading() {
        return isVisible();
    }
}
