package graphics.panels.battle;

import graphics.assets.Sprites;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

/*
Summary:
Holds the Omnis book, as big as the panel allows. It lifts its cover while the mouse is over it.
Clicking the book opens it.
 */
public class OmnisPanel extends StackPane {
    private static final int BOOK_PIXELS_TALL = 88;
    private static final Image CLOSED = Sprites.load("omnis/closed", BOOK_PIXELS_TALL);
    private static final Image HOVER = Sprites.load("omnis/hover", BOOK_PIXELS_TALL);
    private static final Rectangle2D BOOK = new Rectangle2D( // the book without the empty space around it
            7 * Sprites.SCALE, 19 * Sprites.SCALE, 53 * Sprites.SCALE, 69 * Sprites.SCALE);

    private final ImageView book = new ImageView(CLOSED);
    private final Button openButton = new Button();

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

        // A StackPane draws the last item on top
        getChildren().addAll(book, openButton);
    }

    public void setOnOpen(Runnable action) {
        openButton.setOnAction(e -> action.run());
    }

    // Makes the whole book as big as the panel allows, centered
    private void fit(double width, double height) {
        double scale = Math.min(width / BOOK.getWidth(), height / BOOK.getHeight());
        double bookWidth = BOOK.getWidth() * scale;
        double bookHeight = BOOK.getHeight() * scale;
        book.setFitWidth(bookWidth);
        book.setFitHeight(bookHeight);
        book.relocate((width - bookWidth) / 2, (height - bookHeight) / 2);
    }
}
