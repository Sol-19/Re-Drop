package graphics.panels.exploration;

import graphics.assets.Sprites;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.util.Duration;
import story.Line;

/*
Summary:
The dialogue box: a portrait, the speaker's name and what they say,
streamed one letter at a time.
 */
public class DialoguePanel extends BorderPane {
    private static final int PORTRAIT_WIDTH = 130;
    private static final int FACE_WIDTH = 110;
    private static final int TEXT_SIZE = 18;
    private static final Duration LETTER_TIME = Duration.millis(25); // smaller streams faster

    // The player's head, cut out of her standing sprite
    private static final Rectangle2D HEAD = new Rectangle2D(
            22 * Sprites.SCALE, 3 * Sprites.SCALE, 30 * Sprites.SCALE, 22 * Sprites.SCALE);

    private final Label portrait = new Label();
    private final ImageView face = new ImageView(Sprites.load("player/idle"));
    private final Label speaker = new Label();
    // The rest of the line is there but invisible, so words don't jump to the next row while streaming
    private final Text streamedText = new Text();
    private final Text hiddenText = new Text();
    private final Timeline streaming = new Timeline(new KeyFrame(LETTER_TIME, e -> streamLetter()));

    public DialoguePanel() {
        setStyle("-fx-background-color: white; -fx-border-color: #404040; -fx-border-width: 3;");
        setPadding(new Insets(12));

        face.setViewport(HEAD);
        face.setPreserveRatio(true);
        face.setFitWidth(FACE_WIDTH);
        face.setScaleX(-1); // looks toward the words
        portrait.setStyle("-fx-border-color: #808080; -fx-background-color: #e4e4e4;");
        portrait.setAlignment(Pos.CENTER);
        portrait.setMinWidth(PORTRAIT_WIDTH);
        portrait.setMaxHeight(Double.MAX_VALUE); // lets it stretch to the box's height

        speaker.setStyle("-fx-font-weight: bold; -fx-font-size: 16;");
        streamedText.setFont(Font.font(TEXT_SIZE));
        hiddenText.setFont(Font.font(TEXT_SIZE));
        hiddenText.setFill(Color.TRANSPARENT);
        streaming.setCycleCount(Animation.INDEFINITE); // repeats until the line is finished

        VBox words = new VBox(6, speaker, new TextFlow(streamedText, hiddenText));
        words.setPadding(new Insets(0, 12, 0, 12));

        Label hint = new Label("Z: next");
        BorderPane.setAlignment(hint, Pos.BOTTOM_RIGHT);

        setLeft(portrait);
        setCenter(words);
        setRight(hint);
    }

    public void showLine(Line line) {
        speaker.setText(line.speaker());
        ImageView picture = switch (line.speaker()) {
            case "Player" -> face;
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
        streamedText.setText(streamedText.getText() + rest.charAt(0));
        hiddenText.setText(rest.substring(1));
    }
}
