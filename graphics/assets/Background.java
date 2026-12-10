package graphics.assets;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/*
Summary:
The picture behind a scene or a fight, from the backgrounds folder.
Every picture's ground is GROUND_HEIGHT from the bottom, so whoever stands there lines up with it.
 */
public class Background extends ImageView {
    public static final double GROUND_HEIGHT = 0.18; // part of the area's height

    public void show(String name) {
        setImage(Sprites.loadUnscaled("backgrounds/" + name));
    }

    // Fills the area without stretching, and cuts off the same amount on the left and right
    public void fill(double areaWidth, double areaHeight) {
        Image picture = getImage();
        double scale = Math.max(areaWidth / picture.getWidth(), areaHeight / picture.getHeight());
        double width = picture.getWidth() * scale;
        double height = picture.getHeight() * scale;
        setFitWidth(width);
        setFitHeight(height);
        relocate((areaWidth - width) / 2, (1 - GROUND_HEIGHT) * (areaHeight - height));
    }
}
