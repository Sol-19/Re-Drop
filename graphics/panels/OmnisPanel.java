package graphics.panels;

import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

/*
Summary:
Holds the Omnis book. Clicking the book opens its page in the center of the screen.
 */
public class OmnisPanel extends StackPane {
    private static final double PAGE_HEIGHT = 0.8; // part of the screen's height
    private static final double PAGE_RATIO = 1.5;  // the book art is 1.5 times as wide as it is tall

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
        openButton.setOnAction(e -> openPage());

        // A StackPane draws the last item on top
        getChildren().addAll(bookSprite, openButton);
    }

    private void openPage() {
        Window game = getScene().getWindow();
        double height = getScene().getHeight() * PAGE_HEIGHT;
        double width = height * PAGE_RATIO;

        Stage page = new Stage(StageStyle.UNDECORATED); // no Windows title bar
        page.initOwner(game);
        page.initModality(Modality.WINDOW_MODAL); // blocks the game until the page is closed

        Button closeButton = new Button("X");
        closeButton.setCancelButton(true); // Esc also closes the page
        closeButton.setOnAction(e -> page.close());
        StackPane.setAlignment(closeButton, Pos.TOP_RIGHT);

        StackPane content = new StackPane(new Label("THIS IS THE OMNIS PAGE"), closeButton);
        content.setStyle("-fx-border-color: #404040; -fx-border-width: 3; -fx-padding: 10;");

        page.setScene(new Scene(content, width, height));
        page.setX(game.getX() + (game.getWidth() - width) / 2);
        page.setY(game.getY() + (game.getHeight() - height) / 2);
        page.show();
    }
}
