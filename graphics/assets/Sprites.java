package graphics.assets;

import javafx.scene.image.Image;

/*
Summary:
Loads the sprites in this folder. Example: Sprites.load("player/idle")
 */
public class Sprites {
    private static final int HEIGHT = 64 * 8; // 8 times bigger than the 64-pixel sprites

    private Sprites() {
        // only has a static method, never created
    }

    // Enlarged without smoothing (the last false), so the pixel art stays sharp
    public static Image load(String name) {
        return new Image("file:graphics/assets/" + name + ".png", 0, HEIGHT, true, false);
    }
}
