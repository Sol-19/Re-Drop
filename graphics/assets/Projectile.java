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
An elemental slash that flies from a monster to the player. It's hidden until it's fired.
The panel showing it decides how big it is.
 */
public class Projectile extends ImageView {
    private static final Duration FLIGHT_TIME = Duration.seconds(0.3);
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
        setImage(IMAGES.get(element));
        relocate(x, y);
        setTranslateX(0);
        setVisible(true);
        TranslateTransition flight = new TranslateTransition(FLIGHT_TIME, this);
        flight.setToX(-distance);
        flight.setOnFinished(e -> {
            setVisible(false);
            onHit.run();
        });
        flight.play();
    }
}
