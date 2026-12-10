package graphics.assets;

import entities.Entity;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.VBox;

/*
Summary:
Shows the HP of the player or a monster, as text and as a bar.
 */
public class HealthBar extends VBox {
    private final Label text = new Label();
    private final ProgressBar bar = new ProgressBar();

    public HealthBar() {
        super(5);
        getChildren().addAll(text, bar);
    }

    // Call this again whenever the HP changes
    public void show(Entity entity) {
        // Lowercase, because the font's H looks like an X
        text.setText("hp: " + entity.getHealthPoints() + " / " + entity.getMaxHealthPoints());
        // The bar needs a number from 0.0 (empty) to 1.0 (full)
        bar.setProgress((double) entity.getHealthPoints() / entity.getMaxHealthPoints());
    }
}
