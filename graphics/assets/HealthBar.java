package graphics.assets;

import entities.Entity;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/*
Summary:
Shows the HP of the player or a monster, as text and as a bar.
The bar is two pictures: the empty bar, and the full bar on top of it, cut to the HP that's left.
 */
public class HealthBar extends VBox {
    private static final int EDGE = 1; // how many pixels wide the bar's outline is

    private final int scale; // how many times bigger every pixel is
    private final Label text = new Label();
    private final Image fullBar = Sprites.loadUnscaled("ui/hp-full");
    private final ImageView red = new ImageView(fullBar);

    public HealthBar(int scale) {
        super(5);
        this.scale = scale;
        ImageView empty = new ImageView(Sprites.loadUnscaled("ui/hp-empty"));
        empty.setSmooth(false); // keeps the pixels sharp
        empty.setFitWidth(fullBar.getWidth() * scale);
        empty.setFitHeight(fullBar.getHeight() * scale);
        red.setSmooth(false);
        red.setFitHeight(fullBar.getHeight() * scale);

        StackPane bar = new StackPane(empty, red);
        bar.setAlignment(Pos.CENTER_LEFT); // the red part shrinks toward the left
        getChildren().addAll(text, bar);
    }

    // Call this again whenever the HP changes
    public void show(Entity entity) {
        text.setText("HP: " + entity.getHealthPoints() + " / " + entity.getMaxHealthPoints());
        showPart((double) entity.getHealthPoints() / entity.getMaxHealthPoints());
    }

    // From 0.0 (empty) to 1.0 (full). Rounded up, so there's still some red at 1 HP
    private void showPart(double part) {
        double inside = fullBar.getWidth() - 2 * EDGE;
        double width = EDGE + Math.ceil(part * inside);
        red.setViewport(new Rectangle2D(0, 0, width, fullBar.getHeight()));
        red.setFitWidth(width * scale);
    }
}
