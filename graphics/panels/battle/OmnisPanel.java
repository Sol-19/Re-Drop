package graphics.panels.battle;

import graphics.assets.Fonts;
import graphics.assets.Sprites;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import sounds.Sounds;

/*
Summary:
Holds the Omnis book, as big as the panel allows. It lifts its cover while the mouse is over it.
Clicking the book opens it. When Omnis gets a new page, the book shines (a pulsing gold glow
and a "NEW!" tag) until the player opens it.
 */
public class OmnisPanel extends StackPane {
    private static final int BOOK_PIXELS_TALL = 88;
    private static final Image CLOSED = Sprites.load("omnis/closed", BOOK_PIXELS_TALL);
    private static final Image HOVER = Sprites.load("omnis/hover", BOOK_PIXELS_TALL);
    private static final Rectangle2D BOOK = new Rectangle2D( // the book without the empty space around it
            7 * Sprites.SCALE, 19 * Sprites.SCALE, 53 * Sprites.SCALE, 69 * Sprites.SCALE);
    private static final double GLOW_MIN = 10;   // the glow's radius at its smallest
    private static final double GLOW_MAX = 30;   // and at its biggest
    private static final double GLOW_SPREAD = 0.5; // how solid the glow is near the book, from 0 to 1
    private static final Duration GLOW_TIME = Duration.millis(700); // from smallest to biggest
    private static final String NEW_TAG_STYLE =
            "-fx-font-family: '" + Fonts.TITLE + "'; -fx-font-size: 28; -fx-text-fill: gold;";
    private static final double NEW_TAG_TILT = 15; // degrees, clockwise
    private static final double NEW_TAG_EDGE = 4;  // the dark edge around its letters, so it reads on wood
    private static final String NEW_ENTRY_SOUND = "page"; // until it has a sound of its own

    private final ImageView book = new ImageView(CLOSED);
    private final Button openButton = new Button();
    private final Label newTag = new Label("NEW!");
    private final DropShadow glow = new DropShadow(BlurType.GAUSSIAN, Color.GOLD, GLOW_MIN, GLOW_SPREAD, 0, 0);
    private final Timeline pulse = new Timeline(
            new KeyFrame(Duration.ZERO, new KeyValue(glow.radiusProperty(), GLOW_MIN)),
            new KeyFrame(GLOW_TIME, new KeyValue(glow.radiusProperty(), GLOW_MAX)));

    public OmnisPanel() {
        book.setSmooth(false);
        book.setManaged(false);
        book.setViewport(BOOK);
        layoutBoundsProperty().addListener((property, oldBounds, bounds) ->
                fit(bounds.getWidth(), bounds.getHeight()));

        // Invisible, but still clickable. It covers the whole panel so the book shows through
        openButton.setOpacity(0);
        openButton.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        openButton.setCursor(Cursor.HAND);
        openButton.setFocusTraversable(false); // the keyboard can't land on a button nobody can see
        openButton.hoverProperty().addListener((property, wasHovered, isHovered) ->
                book.setImage(isHovered ? HOVER : CLOSED));

        pulse.setAutoReverse(true); // grows, then shrinks back
        pulse.setCycleCount(Animation.INDEFINITE);

        newTag.setStyle(NEW_TAG_STYLE);
        newTag.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, NEW_TAG_EDGE, 1, 0, 0)); // 1 = a solid edge
        newTag.setRotate(NEW_TAG_TILT);
        newTag.setManaged(false);
        newTag.setMouseTransparent(true); // clicks go through it to the book
        newTag.setVisible(false);

        // A StackPane draws the last item on top
        getChildren().addAll(book, newTag, openButton);
    }

    public void setOnOpen(Runnable action) {
        openButton.setOnAction(e -> {
            stopShining();
            action.run();
        });
    }

    // Omnis has a new page: the book glows and wears a "NEW!" tag until it's opened
    public void startShining() {
        book.setEffect(glow);
        newTag.setVisible(true);
        pulse.play();
        Sounds.play(NEW_ENTRY_SOUND);
    }

    public void stopShining() {
        pulse.stop();
        book.setEffect(null);
        newTag.setVisible(false);
    }

    // Makes the whole book as big as the panel allows, centered
    private void fit(double width, double height) {
        double scale = Math.min(width / BOOK.getWidth(), height / BOOK.getHeight());
        double bookWidth = BOOK.getWidth() * scale;
        double bookHeight = BOOK.getHeight() * scale;
        book.setFitWidth(bookWidth);
        book.setFitHeight(bookHeight);
        double bookX = (width - bookWidth) / 2;
        double bookY = (height - bookHeight) / 2;
        book.relocate(bookX, bookY);

        // The tag sits on the book's top-right corner
        newTag.applyCss(); // so its size is known before the first layout
        newTag.autosize();
        newTag.relocate(bookX + bookWidth - newTag.getWidth() / 2, bookY - newTag.getHeight() / 2);
    }
}
