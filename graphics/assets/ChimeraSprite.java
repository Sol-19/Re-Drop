package graphics.assets;

import java.util.EnumMap;
import java.util.Map;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.image.Image;
import javafx.util.Duration;
import variants.Element;
import variants.Variant;

/*
Summary:
The Chimera's picture. It's the whole beast whichever part is selected, so the variant is ignored.
It attacks from where it stands: it takes the attacking part's element and fires that element's projectile.
 */
public class ChimeraSprite extends MonsterSprite {
    private static final String FOLDER = "monsters/Chimera";
    private static final double GAP = 20.0 / 64;  // the empty space in front of it, as part of its sprite's height
    private static final double FEET = 61.0 / 64;
    private static final double CHIMERA_SCALE = 1.5; // how many times bigger it's drawn than the player's sprite

    private final Projectile projectile;
    private final Map<Element, Image> attacks = new EnumMap<>(Element.class);

    public ChimeraSprite(Projectile projectile) {
        this.projectile = projectile;
        for (Element element : Element.values()) {
            String name = element.name().charAt(0) + element.name().substring(1).toLowerCase();
            attacks.put(element, Sprites.load(FOLDER + "/attack" + name));
        }
    }

    @Override
    public void show(Variant variant, boolean glitched) {
        show(glitched);
    }

    public void show(boolean glitched) {
        setScale(CHIMERA_SCALE);
        load(FOLDER, glitched, GAP, FEET, false);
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
}
