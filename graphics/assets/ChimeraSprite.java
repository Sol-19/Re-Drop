package graphics.assets;

import entities.ChimeraPart;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.util.Duration;
import variants.Element;
import variants.Variant;

/*
Summary:
The Chimera's picture: its head, body and tail stitched together, each in its own part's element.
Both idle frames are stitched, so it moves like the other monsters.
It attacks from where it stands: it takes the attacking part's element and fires that element's projectile.
 */
public class ChimeraSprite extends MonsterSprite {
    private static final String FOLDER = "monsters/Chimera";
    private static final double GAP = 20.0 / 64;  // the empty space in front of it, as part of its sprite's height
    private static final double FEET = 61.0 / 64;
    private static final double CHIMERA_SCALE = 1.5; // how many times bigger it's drawn than the player's sprite

    private final Projectile projectile;
    private final Map<Element, Image> attacks = new EnumMap<>(Element.class);
    private final Map<ChimeraPart, Map<Element, Image[]>> pieces = new EnumMap<>(ChimeraPart.class); // one per idle frame
    private final Map<ChimeraPart, Element> elements = new EnumMap<>(Map.of(
        ChimeraPart.HEAD, Element.FIRE,
        ChimeraPart.UPPER_BODY, Element.EARTH,
        ChimeraPart.LOWER_BODY, Element.WIND)); // the parts' elements before any edit
    private final Map<List<Element>, Image[]> stitched = new HashMap<>();
    private final Image hurt = Sprites.load(FOLDER + "/hit");
    private boolean glitched;

    public ChimeraSprite(Projectile projectile) {
        this.projectile = projectile;
        for (Element element : Element.values()) {
            String name = element.name().charAt(0) + element.name().substring(1).toLowerCase();
            attacks.put(element, Sprites.load(FOLDER + "/attack" + name));
            for (ChimeraPart part : ChimeraPart.values()) {
                String piece = FOLDER + "/parts/" + pieceName(part) + "_" + name;
                pieces.computeIfAbsent(part, p -> new EnumMap<>(Element.class))
                      .put(element, new Image[] {Sprites.load(piece), Sprites.load(piece + "2")});
            }
        }
    }

    @Override
    public void show(Variant variant, boolean glitched) {
        show(glitched);
    }

    public void show(boolean glitched) {
        this.glitched = glitched;
        setScale(CHIMERA_SCALE);
        load(pictures(), hurt, glitched, GAP, FEET, false);
    }

    // Redraws one part in its new element
    public void showPart(ChimeraPart part, Element element) {
        elements.put(part, element);
        show(glitched);
    }

    // Rears up in the element's colors and fires its projectile. Runs onHit when it lands and onFinished after
    @Override
    public void attack(Element element, double distance, Runnable onHit, Runnable onFinished) {
        Timeline attack = new Timeline(
            new KeyFrame(Duration.seconds(1.2), e -> {
                showStill(attacks.get(element));
                projectile.setFitHeight(getFitHeight());
                double y = getBoundsInParent().getMinY();
                projectile.fire(element, getFrontX() - projectile.getFitHeight() / 2, y, distance, onHit);
            }),
            new KeyFrame(Duration.seconds(1.9), e -> resumeIdle()),
            new KeyFrame(Duration.seconds(2.3), e -> onFinished.run())
        );
        attack.play();
    }

    private static String pieceName(ChimeraPart part) {
        return switch (part) {
            case HEAD -> "head";
            case UPPER_BODY -> "body";
            case LOWER_BODY -> "tail";
        };
    }

    private Image[] pictures() {
        return stitched.computeIfAbsent(List.copyOf(elements.values()), key -> new Image[] {stitch(0), stitch(1)});
    }

    // Copies each part's visible pixels in one idle frame onto one picture
    private Image stitch(int frame) {
        Image head = pieces.get(ChimeraPart.HEAD).get(elements.get(ChimeraPart.HEAD))[frame];
        int width = (int) head.getWidth();
        int height = (int) head.getHeight();
        WritableImage picture = new WritableImage(width, height);
        PixelWriter writer = picture.getPixelWriter();
        for (ChimeraPart part : ChimeraPart.values()) {
            PixelReader reader = pieces.get(part).get(elements.get(part))[frame].getPixelReader();
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int argb = reader.getArgb(x, y);
                    if (argb >>> 24 != 0) {
                        writer.setArgb(x, y, argb);
                    }
                }
            }
        }
        return picture;
    }
}
