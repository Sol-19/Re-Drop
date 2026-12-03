package graphics.panels;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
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
typed out one letter at a time.
 */
public class DialougePanel extends BorderPane {
    private static final int PORTRAIT_WIDTH = 130;
    private static final int TEXT_SIZE = 18;
    private static final Duration LETTER_TIME = Duration.millis(25); // smaller types faster

    private final Label speaker = new Label();
    // The rest of the line is there but invisible, so words don't jump to the next row while typing
    private final Text typedText = new Text();
    private final Text hiddenText = new Text();
    private final Timeline typing = new Timeline(new KeyFrame(LETTER_TIME, e -> typeLetter()));

    public DialougePanel() {
        setStyle("-fx-background-color: white; -fx-border-color: #404040; -fx-border-width: 3;");
        setPadding(new Insets(12));

        Label portrait = new Label("PORTRAIT");
        portrait.setStyle("-fx-border-color: #808080; -fx-background-color: #e4e4e4;");
        portrait.setAlignment(Pos.CENTER);
        portrait.setMinWidth(PORTRAIT_WIDTH);
        portrait.setMaxHeight(Double.MAX_VALUE); // lets it stretch to the box's height

        speaker.setStyle("-fx-font-weight: bold; -fx-font-size: 16;");
        typedText.setFont(Font.font(TEXT_SIZE));
        hiddenText.setFont(Font.font(TEXT_SIZE));
        hiddenText.setFill(Color.TRANSPARENT);
        typing.setCycleCount(Animation.INDEFINITE); // repeats until the line is finished

        VBox words = new VBox(6, speaker, new TextFlow(typedText, hiddenText));
        words.setPadding(new Insets(0, 12, 0, 12));

        Label hint = new Label("Z: next");
        BorderPane.setAlignment(hint, Pos.BOTTOM_RIGHT);

        setLeft(portrait);
        setCenter(words);
        setRight(hint);
    }

    public void showLine(Line line) {
        speaker.setText(line.speaker());
        typedText.setText("");
        hiddenText.setText(line.text());
        typing.playFromStart();
    }

    public boolean isTyping() {
        return typing.getStatus() == Animation.Status.RUNNING;
    }

    // Shows the whole line at once
    public void finishTyping() {
        typing.stop();
        typedText.setText(typedText.getText() + hiddenText.getText());
        hiddenText.setText("");
    }

    private void typeLetter() {
        if (getScene() == null) {
            return; // another screen is showing, so wait until the player can see the text
        }
        String rest = hiddenText.getText();
        if (rest.isEmpty()) {
            typing.stop();
            return;
        }
        typedText.setText(typedText.getText() + rest.charAt(0));
        hiddenText.setText(rest.substring(1));
    }
}
