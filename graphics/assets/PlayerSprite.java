package graphics.assets;

import entities.Player;
import items.weapons.Weapon;
import java.util.HashMap;
import java.util.Map;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.RotateTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.geometry.Bounds;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;
import sounds.Sounds;

/*
Summary:
The player's picture and her animations. She starts standing and facing right.
The panel showing her decides where she is and how big.
While standing she breathes between two frames. At low HP every sprite has a bandage.
 */
public class PlayerSprite extends ImageView {
    private static final double FEET = 60.0 / 64;       // the sprite is 64 pixels tall and the feet end at pixel 60
    private static final double STRIDE = 0.04;          // how far she runs before the next running sprite
    private static final double LYING_DROP = 20.0 / 64; // moves the lying sprite down 20 pixels, so her body is on the ground
    private static final double ATTACK_STEP = 0.2;      // seconds before the next attack sprite
    private static final Duration BREATH_TIME = Duration.millis(500); // the same tempo as the monsters' idle
    private static final double LOW_HEALTH = 0.3;       // at or below this part of her max HP, she's hurt
    private static final double ARROW_RAISE = -3.0 / 64; // the arrow on her bow is 3 pixels above the middle of arrow.png

    private static final Image LYING = Sprites.load("player/defeat");
    private static final Map<String, Image> SPRITES = new HashMap<>(); // loaded once each

    private final Timeline breathing = new Timeline(new KeyFrame(BREATH_TIME, e -> breathe()));
    private String idleSprite = "idle";
    private boolean breathedIn = false;
    private String shown; // the sprite on screen, or null while she's lying down
    private boolean lowHealth = false;
    private int lastRunFrame = -1;

    public PlayerSprite() {
        setPreserveRatio(true);
        breathing.setCycleCount(Animation.INDEFINITE);
        stand();
        faceRight();
    }

    // How far down the sprite her feet are, so she can stand on the ground
    public double getFeetY() {
        return getFitHeight() * FEET;
    }

    // Switches to the bandaged sprites at low HP, and back after healing
    public void showHealth(Player player) {
        boolean low = player.getHealthPoints() <= LOW_HEALTH * player.getMaxHealthPoints();
        if (low != lowHealth) {
            lowHealth = low;
            if (shown != null) {
                show(shown);
            }
        }
    }

    public void stand() {
        idle("idle");
    }

    // Stands with the weapon in her hands
    public void hold(Weapon weapon) {
        setTranslateY(0); // back up, if she was lying down
        idle(WeaponSprites.of(weapon).idle());
    }

    private void idle(String sprite) {
        idleSprite = sprite;
        breathedIn = false;
        show(sprite);
        breathing.playFromStart();
    }

    private void breathe() {
        breathedIn = !breathedIn;
        show(breathedIn ? idleSprite + "2" : idleSprite);
    }

    // Holds one sprite, without breathing
    private void still(String sprite) {
        breathing.stop();
        show(sprite);
    }

    // She dashes forward, hits, then goes back. With a bow she stays and shoots the arrow the distance instead.
    // Runs onHit when the weapon or arrow lands and onFinished once she's back
    public void attack(Weapon weapon, double distance, Projectile arrow, Runnable onHit, Runnable onFinished) {
        WeaponSprites sprites = WeaponSprites.of(weapon);
        double reach = sprites.ranged() ? 0 : distance;

        Timeline attack = new Timeline(
            new KeyFrame(Duration.ZERO, e -> still(sprites.attack().get(0))),
            new KeyFrame(Duration.seconds(ATTACK_STEP), e -> still(sprites.attack().get(1))),
            new KeyFrame(Duration.seconds(ATTACK_STEP * 2), e -> still(sprites.attack().get(2))),
            new KeyFrame(Duration.seconds(ATTACK_STEP * 3), e -> {
                if (sprites.ranged()) {
                    shoot(arrow, distance, onHit);
                } else {
                    onHit.run();
                }
                still(sprites.attack().get(3));
            }, new KeyValue(translateXProperty(), reach)),
            new KeyFrame(Duration.seconds(ATTACK_STEP * 5), e -> hold(weapon), new KeyValue(translateXProperty(), reach)),
            new KeyFrame(Duration.seconds(ATTACK_STEP * 7), e -> onFinished.run(), new KeyValue(translateXProperty(), 0))
        );
        attack.play();
    }

    // The arrow leaves from where it's drawn on her bow, at the same pixel size as her
    private void shoot(Projectile arrow, double distance, Runnable onHit) {
        arrow.setFitHeight(getFitHeight());
        Bounds bounds = getBoundsInParent();
        arrow.fireArrow(bounds.getMinX(), bounds.getMinY() + ARROW_RAISE * getFitHeight(), distance, onHit);
    }

    // Shows that she's hurt for a moment, then runs onFinished
    public void hit(Runnable onFinished) {
        still("hit");
        PauseTransition hurt = new PauseTransition(Duration.seconds(0.4));
        hurt.setOnFinished(e -> onFinished.run());
        hurt.play();
    }

    // She tips forward and falls to the ground. Runs onFinished after a moment
    public void die(Runnable onFinished) {
        breathing.stop();
        RotateTransition tip = new RotateTransition(Duration.seconds(0.4), this);
        tip.setToAngle(45);
        tip.setOnFinished(e -> {
            setRotate(0); // the lying sprite is already drawn sideways
            shown = null;
            setImage(LYING);
        });

        TranslateTransition fall = new TranslateTransition(Duration.seconds(0.25), this);
        fall.setToY(getFitHeight() * LYING_DROP);
        fall.setInterpolator(Interpolator.EASE_IN); // speeds up as she falls

        SequentialTransition death = new SequentialTransition(tip, fall, new PauseTransition(Duration.seconds(0.8)));
        death.setOnFinished(e -> onFinished.run());
        death.play();
    }

    private void lieDown() {
        breathing.stop();
        shown = null;
        setImage(LYING);
        setTranslateY(getFitHeight() * LYING_DROP);
    }

    // The hammer's attack sprites are 84 pixels tall instead of 64, so they're shown bigger to keep her the same size
    private void show(String sprite) {
        double scale = sprite.startsWith("hammer-attack") ? 84.0 / 64 : 1;
        setScaleX(Math.copySign(scale, getScaleX())); // keeps the side she's facing
        setScaleY(scale);
        shown = sprite;
        setImage(picture(sprite));
    }

    // The bandaged picture at low HP. A sprite without one (like the dagger's) stays as it is
    private Image picture(String sprite) {
        if (lowHealth) {
            Image bandaged = SPRITES.computeIfAbsent("player/low-health-" + sprite, Sprites::load);
            if (!bandaged.isError()) {
                return bandaged;
            }
        }
        return SPRITES.computeIfAbsent("player/" + sprite, Sprites::load);
    }

    // Switches between the running sprites as x (a part of the screen's width) changes
    public void run(double x) {
        int frame = (int) (x / STRIDE);
        if (frame != lastRunFrame) {
            Sounds.play("footstep");
            lastRunFrame = frame;
        }
        still(frame % 2 == 0 ? "run1" : "run2");
    }

    public void faceLeft() {
        setScaleX(1);
    }

    public void faceRight() {
        setScaleX(-1); // the sprites are drawn facing left, so this flips them
    }

    // She lies on the ground for a moment, then gets up. Runs onFinished once she's standing
    public void getUp(Runnable onFinished) {
        lieDown();

        Timeline gettingUp = new Timeline(
            new KeyFrame(Duration.seconds(2), e -> {
                still("hit");
                setTranslateY(0);
            }),
            new KeyFrame(Duration.seconds(2.7), e -> {
                stand();
                onFinished.run();
            })
        );
        gettingUp.play();
    }
}
