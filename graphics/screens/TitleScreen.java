package graphics.screens;

import graphics.assets.Fonts;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.geometry.Pos;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.util.Duration;

/*
Summary:
The title screen: the movie of every place in the story, with the title and a blinking prompt on top.
 */
public class TitleScreen extends MovieScreen {
    private static final double TITLE_SIZE = 120;
    private static final double TITLE_OUTLINE = 6;
    private static final double PROMPT_SIZE = 32;
    private static final double PROMPT_OUTLINE = 3;
    private static final double TEXT_SPACING = 48;

    private static final Duration BLINK_TIME = Duration.seconds(0.9);
    private static final double BLINK_LOWEST = 0.3; // the prompt's opacity at the bottom of a blink

    private final FadeTransition blink;

    public TitleScreen() {
        Text title = outlinedText("Re:Drop", Fonts.TITLE, TITLE_SIZE, TITLE_OUTLINE);
        Text prompt = outlinedText("Press Enter to start", Fonts.TEXT, PROMPT_SIZE, PROMPT_OUTLINE);
        VBox texts = new VBox(TEXT_SPACING, title, prompt);
        texts.setAlignment(Pos.CENTER);
        getChildren().add(texts);

        blink = new FadeTransition(BLINK_TIME, prompt);
        blink.setFromValue(1);
        blink.setToValue(BLINK_LOWEST);
        blink.setAutoReverse(true);
        blink.setCycleCount(Animation.INDEFINITE);

        play();
        blink.play();
    }

    @Override
    public void stop() {
        super.stop();
        blink.stop();
    }
}
