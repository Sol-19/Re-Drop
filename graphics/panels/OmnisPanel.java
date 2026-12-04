package graphics.panels;

import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

/*
Summary:
Holds the Omnis book. Clicking the book opens it.
 */
public class OmnisPanel extends StackPane {
    // Placeholder until the book sprite is ready
    private final Label bookSprite = new Label("OMNIS BOOK SPRITE");
    private final Button openButton = new Button();

    public OmnisPanel() {
        setStyle("-fx-border-color: #404040; -fx-border-width: 3;");

        // Invisible, but still clickable. It covers the whole panel so the sprite shows through
        openButton.setOpacity(0);
        openButton.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        openButton.setCursor(Cursor.HAND);
        openButton.setFocusTraversable(false); // the keyboard can't land on a button nobody can see

        // A StackPane draws the last item on top
        getChildren().addAll(bookSprite, openButton);
    }

    public void setOnOpen(Runnable action) {
        openButton.setOnAction(e -> action.run());
    }
}
