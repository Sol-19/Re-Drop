package graphics.panels.battle;

import graphics.assets.Fonts;
import graphics.assets.Sprites;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.transform.Scale;
import javafx.util.Duration;

/*
Summary:
Error windows that pile up over the battle when a broken edit goes through. Each new one
lands a step lower and to the right of the last, like a computer that's crashing.
Clicks go through them, and they all disappear after a moment.
 */
public class ErrorSpam extends Pane {
    private static final Image WINDOW = Sprites.loadUnscaled("ui/error-window");
    private static final int WINDOW_COUNT = 12;
    private static final Duration POP_DELAY = Duration.millis(80); // between two windows
    private static final Duration SHOW_TIME = Duration.seconds(2.5); // from the first window until they all go
    private static final double WINDOW_WIDTH = 0.25; // part of the screen's width
    private static final double STACK_STEP = 24;     // how far right and down the next window lands
    private static final double START = 0.1;         // the first window's corner, as part of the screen's size
    private static final double RESTART_SHIFT = 60;  // a stack that reaches the edge starts again this far right

    // Where things are in error-window.png, in its own pixels
    private static final double TITLE_X = 24;
    private static final double TITLE_Y = 14;
    private static final double MESSAGE_Y = 170;
    private static final double BUTTON_X = 258;
    private static final double BUTTON_Y = 306;
    private static final double BUTTON_WIDTH = 222;
    private static final double BUTTON_HEIGHT = 78;
    private static final int TITLE_SIZE = 40;
    private static final int TEXT_SIZE = 34;

    private Timeline spam = new Timeline();

    public ErrorSpam() {
        setMouseTransparent(true); // the player can still see and click what's under it
    }

    // Pops the windows one by one, then clears them
    public void spam() {
        spam.stop();
        getChildren().clear();
        spam = new Timeline();

        double scale = getWidth() * WINDOW_WIDTH / WINDOW.getWidth();
        double width = WINDOW.getWidth() * scale;
        double height = WINDOW.getHeight() * scale;
        double stackX = getWidth() * START;
        double x = stackX;
        double y = getHeight() * START;
        for (int i = 0; i < WINDOW_COUNT; i++) {
            if (x + width > getWidth() || y + height > getHeight()) { // it would leave the screen
                stackX += RESTART_SHIFT;
                x = stackX;
                y = getHeight() * START;
            }
            Pane window = createWindow(scale);
            window.relocate(x, y);
            spam.getKeyFrames().add(new KeyFrame(POP_DELAY.multiply(i), e -> getChildren().add(window)));
            x += STACK_STEP;
            y += STACK_STEP;
        }
        spam.getKeyFrames().add(new KeyFrame(SHOW_TIME, e -> getChildren().clear()));
        spam.play();
    }

    // One window, drawn in the picture's own pixels and then shrunk to its size on the screen
    private static Pane createWindow(double scale) {
        Label title = createText("ERROR", TITLE_SIZE, Color.WHITE);
        title.relocate(TITLE_X, TITLE_Y);

        Label message = createText("monster.exe has stopped responding", TEXT_SIZE, Color.BLACK);
        message.setPrefWidth(WINDOW.getWidth());
        message.setAlignment(Pos.CENTER);
        message.relocate(0, MESSAGE_Y);

        Label ok = createText("OK", TEXT_SIZE, Color.BLACK);
        ok.setPrefSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        ok.setAlignment(Pos.CENTER);
        ok.relocate(BUTTON_X, BUTTON_Y);

        Pane window = new Pane(new ImageView(WINDOW), title, message, ok);
        window.getTransforms().add(new Scale(scale, scale)); // shrinks from its top-left corner
        return window;
    }

    private static Label createText(String text, int size, Color color) {
        Label label = new Label(text);
        label.setFont(Font.font(Fonts.TEXT, FontWeight.BOLD, size));
        label.setTextFill(color);
        return label;
    }
}
