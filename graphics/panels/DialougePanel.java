package graphics.panels;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

/*
Summary:
The dialogue box: a portrait, the speaker's name and what they say.
 */
public class DialougePanel extends BorderPane {
    private static final int PORTRAIT_WIDTH = 130;

    public DialougePanel() {
        setStyle("-fx-background-color: white; -fx-border-color: #404040; -fx-border-width: 3;");
        setPadding(new Insets(12));

        Label portrait = new Label("PORTRAIT");
        portrait.setStyle("-fx-border-color: #808080; -fx-background-color: #e4e4e4;");
        portrait.setAlignment(Pos.CENTER);
        portrait.setMinWidth(PORTRAIT_WIDTH);
        portrait.setMaxHeight(Double.MAX_VALUE); // lets it stretch to the box's height

        Label speaker = new Label("SPEAKER NAME");
        speaker.setStyle("-fx-font-weight: bold; -fx-font-size: 16;");
        Label text = new Label("DIALOGUE TEXT");
        text.setStyle("-fx-font-size: 18;");

        VBox words = new VBox(6, speaker, text);
        words.setPadding(new Insets(0, 12, 0, 12));

        setLeft(portrait);
        setCenter(words);
    }
}
