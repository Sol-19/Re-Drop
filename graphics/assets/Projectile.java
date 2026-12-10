package graphics.assets;

import java.util.EnumMap;
import java.util.Map;
import javafx.animation.TranslateTransition;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;
import variants.Element;

/*
Summary:
Something that flies across the arena: an elemental slash from a monster to the player,
or the player's arrow to the monster. It's hidden until it's fired.
Whoever fires it decides how big it is.
 */
public class Projectile extends ImageView {
    private static final Duration FLIGHT_TIME = Duration.seconds(0.3);
    private static final Image ARROW = Sprites.load("projectiles/arrow"); // points right
    private static final Map<Element, Image> IMAGES = new EnumMap<>(Element.class);

    static {
        for (Element element : Element.values()) {
            IMAGES.put(element, Sprites.load("projectiles/" + element.name().toLowerCase()));
        }
    }

    public Projectile() {
        setPreserveRatio(true);
        setManaged(false); // placed by hand, so it never moves the fighters around
        setVisible(false);
    }

    // Flies left from (x, y) for distance, then hides and runs onHit
    public void fire(Element element, double x, double y, double distance, Runnable onHit) {
        fly(IMAGES.get(element), x, y, -distance, onHit);
    }

    // Flies right from (x, y) for distance, then hides and runs onHit
    public void fireArrow(double x, double y, double distance, Runnable onHit) {
        fly(ARROW, x, y, distance, onHit);
    }

    // A negative toX goes left
    private void fly(Image image, double x, double y, double toX, Runnable onHit) {
        setImage(image);
        relocate(x, y);
        setTranslateX(0);
        setVisible(true);
        TranslateTransition flight = new TranslateTransition(FLIGHT_TIME, this);
        flight.setToX(toX);
        flight.setOnFinished(e -> {
            setVisible(false);
            onHit.run();
        });
        flight.play();
    }
}
