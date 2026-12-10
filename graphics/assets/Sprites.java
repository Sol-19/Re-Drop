package graphics.assets;

import javafx.scene.image.Image;

/*
Summary:
Loads the sprites in this folder. Example: Sprites.load("player/idle")
 */
public class Sprites {
    public static final int SCALE = 8; // how many times bigger every pixel is
    private static final int HEIGHT = 64 * SCALE; // the sprites are 64 pixels tall

    private Sprites() {
        // only has a static method, never created
    }

    // Enlarged without smoothing (the last false), so the pixel art stays sharp
    public static Image load(String name) {
        return new Image("file:graphics/assets/" + name + ".png", 0, HEIGHT, true, false);
    }

    // For a sprite that isn't 64 pixels tall
    public static Image load(String name, int pixelsTall) {
        return new Image("file:graphics/assets/" + name + ".png", 0, pixelsTall * SCALE, true, false);
    }

    public static Image loadUnscaled(String name) {
        return new Image("file:graphics/assets/" + name + ".png");
    }
}
