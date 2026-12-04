package graphics.assets;

import java.util.Random;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/*
Summary:
Makes a sprite look glitched: black and purple, with rows out of place and loose pieces around it.
It's random, so every picture is different.
 */
public class GlitchEffect {
    private static final int PIXEL = Sprites.SCALE; // the size of one pixel of the sprite
    private static final Color[] COLORS = { // darkest first
        Color.web("#050308"), Color.web("#250b3c"), Color.web("#45157a"), Color.web("#6b21a8"), Color.web("#c084e6")
    };
    private static final Random RANDOM = new Random();

    private GlitchEffect() {
        // only has static methods, never created
    }

    public static Image apply(Image sprite) {
        Canvas canvas = new Canvas(sprite.getWidth(), sprite.getHeight());
        GraphicsContext pen = canvas.getGraphicsContext2D();
        int shift = 0;
        for (int y = 0; y < sprite.getHeight() / PIXEL; y++) {
            if (y % 3 == 0) { // every 3 rows move together
                shift = chance(0.3) ? RANDOM.nextInt(-6, 7) : 0;
            }
            for (int x = 0; x < (int) sprite.getWidth() / PIXEL; x++) {
                Color color = sprite.getPixelReader().getColor(x * PIXEL, y * PIXEL);
                if (color.getOpacity() < 0.3) {
                    continue; // nothing here
                }
                draw(pen, x + shift, y, 1, 1, COLORS[(int) (color.getBrightness() * 3.99)]);
                if (chance(0.03)) { // a loose piece
                    draw(pen, x + RANDOM.nextInt(-12, 8), y - 2, RANDOM.nextInt(2, 9), RANDOM.nextInt(1, 4), COLORS[RANDOM.nextInt(COLORS.length)]);
                }
            }
        }
        SnapshotParameters transparent = new SnapshotParameters();
        transparent.setFill(Color.TRANSPARENT);
        return canvas.snapshot(transparent, null);
    }

    private static void draw(GraphicsContext pen, int x, int y, int width, int height, Color color) {
        pen.setFill(color);
        pen.fillRect(x * PIXEL, y * PIXEL, width * PIXEL, height * PIXEL);
    }

    private static boolean chance(double odds) {
        return RANDOM.nextDouble() < odds;
    }
}
