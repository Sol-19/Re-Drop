package graphics.screens;

import graphics.assets.Fonts;
import graphics.assets.Sprites;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Pos;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeType;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.util.Duration;

/*
Summary:
The title screen. Like a movie, the camera slowly pans across each place of the story,
fades to black, and moves on to the next one, forever. The title sits on top.
The text is cream with a black outline, so it can be read on the bright park and the dark dungeon alike.
 */
public class TitleScreen extends StackPane {
    private static final String[] PLACES = {"cas", "dungeon", "forest", "valtoria"}; // in story order
    private static final Duration PAN_TIME = Duration.seconds(14); // one place, from its left edge to its right
    private static final Duration CUT_TIME = Duration.seconds(1); // the fade from and to black

    private static final Color TEXT_COLOR = Color.web("#F3E3B5");
    private static final Color OUTLINE_COLOR = Color.web("#1A1410");
    private static final double TITLE_SIZE = 120;
    private static final double TITLE_OUTLINE = 6;
    private static final double PROMPT_SIZE = 32;
    private static final double PROMPT_OUTLINE = 3;
    private static final double SHADOW_RADIUS = 16;
    private static final double TEXT_SPACING = 48;

    private static final Duration BLINK_TIME = Duration.seconds(0.9);
    private static final double BLINK_LOWEST = 0.3; // the prompt's opacity at the bottom of a blink

    // Dark at the top and bottom like a movie, clear in the middle
    private static final String LETTERBOX_STYLE = "-fx-background-color: linear-gradient(to bottom, "
            + "rgba(0,0,0,0.7) 0%, transparent 30%, transparent 70%, rgba(0,0,0,0.7) 100%);";

    private final ImageView picture = new ImageView();
    private final Pane pictureArea = new Pane(picture);
    private final Region black = new Region();
    private final DoubleProperty panned = new SimpleDoubleProperty(); // 0 = left edge, 1 = right edge
    private final Timeline camera = new Timeline();
    private final FadeTransition blink;
    private int place = 0;

    public TitleScreen() {
        setStyle(Fonts.TEXT_STYLE + "-fx-background-color: black;");

        picture.setManaged(false); // it's wider than the screen, so the screen mustn't grow to fit it
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(pictureArea.widthProperty());
        clip.heightProperty().bind(pictureArea.heightProperty());
        pictureArea.setClip(clip);

        Region letterbox = new Region();
        letterbox.setStyle(LETTERBOX_STYLE);
        black.setStyle("-fx-background-color: black;");

        Text title = outlinedText("Re:Drop", Fonts.TITLE, TITLE_SIZE, TITLE_OUTLINE);
        Text prompt = outlinedText("Press Enter to start", Fonts.TEXT, PROMPT_SIZE, PROMPT_OUTLINE);
        VBox texts = new VBox(TEXT_SPACING, title, prompt);
        texts.setAlignment(Pos.CENTER);

        getChildren().addAll(pictureArea, letterbox, black, texts);

        blink = new FadeTransition(BLINK_TIME, prompt);
        blink.setFromValue(1);
        blink.setToValue(BLINK_LOWEST);
        blink.setAutoReverse(true);
        blink.setCycleCount(Animation.INDEFINITE);

        panned.addListener((value, old, now) -> placePicture());
        pictureArea.widthProperty().addListener((value, old, now) -> placePicture());
        pictureArea.heightProperty().addListener((value, old, now) -> placePicture());

        planCamera();
        showPlace();
        blink.play();
    }

    // Called when the title screen is left, so nothing keeps running behind the game
    public void stop() {
        camera.stop();
        blink.stop();
    }

    // One run of the camera: fade in, pan across, fade out. Then the next place, from the start
    private void planCamera() {
        Duration fadeOutStart = PAN_TIME.subtract(CUT_TIME);
        camera.getKeyFrames().addAll(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(panned, 0),
                        new KeyValue(black.opacityProperty(), 1)),
                new KeyFrame(CUT_TIME,
                        new KeyValue(black.opacityProperty(), 0)),
                new KeyFrame(fadeOutStart,
                        new KeyValue(black.opacityProperty(), 0)),
                new KeyFrame(PAN_TIME,
                        new KeyValue(panned, 1, Interpolator.EASE_BOTH),
                        new KeyValue(black.opacityProperty(), 1)));
        camera.setOnFinished(e -> {
            place = (place + 1) % PLACES.length;
            showPlace();
        });
    }

    private void showPlace() {
        picture.setImage(Sprites.loadUnscaled("title/" + PLACES[place]));
        placePicture();
        camera.playFromStart();
    }

    // Fills the screen without stretching, then slides the picture as far as the camera has panned
    private void placePicture() {
        Image image = picture.getImage();
        double areaWidth = pictureArea.getWidth();
        double areaHeight = pictureArea.getHeight();
        if (image == null || areaWidth == 0 || areaHeight == 0) {
            return; // not on the screen yet
        }
        double scale = Math.max(areaWidth / image.getWidth(), areaHeight / image.getHeight());
        double width = image.getWidth() * scale;
        double height = image.getHeight() * scale;
        picture.setFitWidth(width);
        picture.setFitHeight(height);
        picture.relocate(-panned.get() * (width - areaWidth), (areaHeight - height) / 2);
    }

    private static Text outlinedText(String words, String font, double size, double outline) {
        Text text = new Text(words);
        text.setFont(Font.font(font, size));
        text.setFill(TEXT_COLOR);
        text.setStroke(OUTLINE_COLOR);
        text.setStrokeWidth(outline);
        text.setStrokeType(StrokeType.OUTSIDE); // keeps the letters their full size
        text.setEffect(new DropShadow(SHADOW_RADIUS, Color.BLACK));
        return text;
    }
}
