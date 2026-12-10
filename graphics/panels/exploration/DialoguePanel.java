package graphics.panels.exploration;

import graphics.assets.Fonts;
import graphics.assets.Sprites;
import graphics.assets.Wood;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.util.Duration;
import sounds.Sounds;
import story.Line;

/*
Summary:
The dialogue box: a portrait, the speaker's name and what they say,
streamed one letter at a time.
 */
public class DialoguePanel extends BorderPane {
    private static final int PORTRAIT_WIDTH = 130;
    private static final int FACE_WIDTH = 110;
    private static final int TEXT_SIZE = 22;
    private static final Duration LETTER_TIME = Duration.millis(25); // smaller streams faster
    private static final int BLIP_EVERY = 2;

    // Their heads, cut out of their standing sprites
    private static final Rectangle2D HEAD = new Rectangle2D(
            22 * Sprites.SCALE, 3 * Sprites.SCALE, 30 * Sprites.SCALE, 22 * Sprites.SCALE);
    // The Omnis book's cover, without the empty space around it
    private static final Rectangle2D BOOK = new Rectangle2D(
            7 * Sprites.SCALE, 19 * Sprites.SCALE, 53 * Sprites.SCALE, 69 * Sprites.SCALE);
    private static final int BOOK_PIXELS_TALL = 88;
    private static final double BOOK_SIZE = 0.95; // how much of the portrait's height the book fills

    private static final Rectangle2D ELOWEN_HEAD = new Rectangle2D(
            3 * Sprites.SCALE, 0, 26 * Sprites.SCALE, 20 * Sprites.SCALE);
    private static final Rectangle2D KNIGHT_HEAD = new Rectangle2D(
            0, 3 * Sprites.SCALE, 30 * Sprites.SCALE, 22 * Sprites.SCALE);
    private static final Rectangle2D NARRATOR_HEAD = new Rectangle2D(
            6 * Sprites.SCALE, 0, 50 * Sprites.SCALE, 38 * Sprites.SCALE);
    private static final Rectangle2D WOLF_HEAD = new Rectangle2D(
            54 * Sprites.SCALE, 22 * Sprites.SCALE, 24 * Sprites.SCALE, 26 * Sprites.SCALE);

    // How many pixels tall their sprites are
    private static final int ELOWEN_HEIGHT = 54;
    private static final int KNIGHT_HEIGHT = 56;
    private static final int NARRATOR_HEIGHT = 69;
    private static final int CHEST_HEIGHT = 20;

    private final Label portrait = new Label();
    private final ImageView playerFace = createFace(Sprites.load("player/idle"), HEAD);
    private final ImageView elowenFace = createFace(Sprites.load("people/elowen/idle1", ELOWEN_HEIGHT), ELOWEN_HEAD);
    private final ImageView knightFace = createFace(Sprites.load("people/knight/idle1", KNIGHT_HEIGHT), KNIGHT_HEAD);
    private final ImageView narratorFace = createFace(Sprites.load("people/narrator", NARRATOR_HEIGHT), NARRATOR_HEAD);
    private final ImageView wolfFace = createFace(Sprites.load("monsters/Wolf/GaleWolf/idle1"), WOLF_HEAD);
    private final ImageView chestPicture = createFace(Sprites.load("chest/closed", CHEST_HEIGHT), null); // all of it
    private final ImageView book = new ImageView(Sprites.load("omnis/closed", BOOK_PIXELS_TALL));
    private final Label speaker = new Label();
    // The rest of the line is there but invisible, so words don't jump to the next row while streaming
    private final Text streamedText = new Text();
    private final Text hiddenText = new Text();
    private final Timeline streaming = new Timeline(new KeyFrame(LETTER_TIME, e -> streamLetter()));
    private double pitch = 1.0;
    private int lettersSpoken = 0;

    public DialoguePanel() {
        setStyle(Wood.PANEL_STYLE);
        setPadding(new Insets(12));

        wolfFace.setScaleX(1); // the wolf is drawn facing right, so it already looks toward the words
        book.setViewport(BOOK);
        book.setPreserveRatio(true);
        book.fitHeightProperty().bind(portrait.heightProperty().multiply(BOOK_SIZE));
        portrait.setStyle("-fx-border-color: #808080; -fx-background-color: #e4e4e4; -fx-text-fill: black;");
        portrait.setAlignment(Pos.CENTER);
        portrait.setMinWidth(PORTRAIT_WIDTH);
        portrait.setMaxHeight(Double.MAX_VALUE); // lets it stretch to the box's height

        speaker.setStyle("-fx-font-weight: bold;");
        streamedText.setFont(Font.font(Fonts.TEXT, TEXT_SIZE));
        streamedText.setFill(Color.WHITE);
        hiddenText.setFont(Font.font(Fonts.TEXT, TEXT_SIZE));
        hiddenText.setFill(Color.TRANSPARENT);
        streaming.setCycleCount(Animation.INDEFINITE); // repeats until the line is finished

        VBox words = new VBox(6, speaker, new TextFlow(streamedText, hiddenText));
        words.setPadding(new Insets(0, 12, 0, 12));

        Label hint = new Label("Space: next"); // Z and Enter work too
        BorderPane.setAlignment(hint, Pos.BOTTOM_RIGHT);

        setLeft(portrait);
        setCenter(words);
        setRight(hint);
    }

    // Cuts the head out of a sprite. With no head, it shows the whole picture
    private static ImageView createFace(Image sprite, Rectangle2D head) {
        ImageView face = new ImageView(sprite);
        face.setViewport(head);
        face.setPreserveRatio(true);
        face.setFitWidth(FACE_WIDTH);
        face.setScaleX(-1); // looks toward the words
        return face;
    }

    public void showLine(Line line) {
        speaker.setText(line.speaker());
        pitch = switch (line.speaker()) {
            case "Omnis", "Encyclopedia", "Chest" -> 0.7;
            case "Gale Wolf" -> 0.6;
            case "Earl" -> 0.85;
            case "Knights" -> 0.9;
            case "Elowen", "Female Guide", "Misha" -> 1.2;
            case "Kid" -> 1.5;
            default -> 1.0;
        };
        lettersSpoken = 0;
        ImageView picture = switch (line.speaker()) {
            case "Player" -> playerFace;
            case "Elowen", "Female Guide" -> elowenFace;
            case "Knights" -> knightFace;
            case "Gale Wolf" -> wolfFace;
            case "Chest" -> chestPicture;
            case "Omnis", "Encyclopedia" -> book;
            case "" -> narratorFace; // tells what happens
            default -> null; // no art yet
        };
        portrait.setGraphic(picture);
        portrait.setText(picture == null ? "PORTRAIT" : "");
        streamedText.setText("");
        hiddenText.setText(line.text());
        streaming.playFromStart();
    }

    public boolean isStreaming() {
        return streaming.getStatus() == Animation.Status.RUNNING;
    }

    // Shows the whole line at once
    public void finishStreaming() {
        streaming.stop();
        streamedText.setText(streamedText.getText() + hiddenText.getText());
        hiddenText.setText("");
    }

    private void streamLetter() {
        if (getScene() == null) {
            return; // another screen is showing, so wait until the player can see the text
        }
        String rest = hiddenText.getText();
        if (rest.isEmpty()) {
            streaming.stop();
            return;
        }
        char letter = rest.charAt(0);
        streamedText.setText(streamedText.getText() + letter);
        hiddenText.setText(rest.substring(1));
        if (Character.isLetterOrDigit(letter) && lettersSpoken++ % BLIP_EVERY == 0) {
            Sounds.play("dialog", pitch);
        }
    }
}
