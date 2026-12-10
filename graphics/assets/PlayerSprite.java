package graphics.assets;

import items.weapons.Weapon;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.RotateTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;
import sounds.Sounds;

/*
Summary:
The player's picture and her animations. She starts standing and facing right.
The panel showing her decides where she is and how big.
 */
public class PlayerSprite extends ImageView {
    private static final double FEET = 60.0 / 64;       // the sprite is 64 pixels tall and the feet end at pixel 60
    private static final double STRIDE = 0.04;          // how far she runs before the next running sprite
    private static final double LYING_DROP = 20.0 / 64; // moves the lying sprite down 20 pixels, so her body is on the ground
    private static final double ATTACK_STEP = 0.2;      // seconds before the next attack sprite

    private static final Image LYING = Sprites.load("player/defeat");
    private static final Image HURT = Sprites.load("player/hit");
    private static final Image IDLE = Sprites.load("player/idle");
    private static final Image[] RUN = {Sprites.load("player/run1"), Sprites.load("player/run2")};

    private int lastRunFrame = -1;

    public PlayerSprite() {
        setPreserveRatio(true);
        stand();
        faceRight();
    }

    // How far down the sprite her feet are, so she can stand on the ground
    public double getFeetY() {
        return getFitHeight() * FEET;
    }

    public void stand() {
        setImage(IDLE);
    }

    // Stands with the weapon in her hands
    public void hold(Weapon weapon) {
        setTranslateY(0); // back up, if she was lying down
        show(WeaponSprites.of(weapon).idle());
    }

    // She dashes forward, hits, then goes back. Runs onHit when the weapon lands and onFinished once she's back
    public void attack(Weapon weapon, double distance, Runnable onHit, Runnable onFinished) {
        WeaponSprites sprites = WeaponSprites.of(weapon);
        double reach = sprites.ranged() ? 0 : distance;

        Timeline attack = new Timeline(
            new KeyFrame(Duration.ZERO, e -> show(sprites.attack().get(0))),
            new KeyFrame(Duration.seconds(ATTACK_STEP), e -> show(sprites.attack().get(1))),
            new KeyFrame(Duration.seconds(ATTACK_STEP * 2), e -> show(sprites.attack().get(2))),
            new KeyFrame(Duration.seconds(ATTACK_STEP * 3), e -> {
                onHit.run();
                show(sprites.attack().get(3));
            }, new KeyValue(translateXProperty(), reach)),
            new KeyFrame(Duration.seconds(ATTACK_STEP * 5), e -> hold(weapon), new KeyValue(translateXProperty(), reach)),
            new KeyFrame(Duration.seconds(ATTACK_STEP * 7), e -> onFinished.run(), new KeyValue(translateXProperty(), 0))
        );
        attack.play();
    }

    // Shows that she's hurt for a moment, then runs onFinished
    public void hit(Runnable onFinished) {
        show("hit");
        PauseTransition hurt = new PauseTransition(Duration.seconds(0.4));
        hurt.setOnFinished(e -> onFinished.run());
        hurt.play();
    }

    // She tips forward and falls to the ground. Runs onFinished after a moment
    public void die(Runnable onFinished) {
        RotateTransition tip = new RotateTransition(Duration.seconds(0.4), this);
        tip.setToAngle(45);
        tip.setOnFinished(e -> {
            setRotate(0); // the lying sprite is already drawn sideways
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
        setImage(LYING);
        setTranslateY(getFitHeight() * LYING_DROP);
    }

    // The hammer's attack sprites are 84 pixels tall instead of 64, so they're shown bigger to keep her the same size
    private void show(String sprite) {
        double scale = sprite.startsWith("hammer-attack") ? 84.0 / 64 : 1;
        setScaleX(Math.copySign(scale, getScaleX())); // keeps the side she's facing
        setScaleY(scale);
        setImage(Sprites.load("player/" + sprite));
    }

    // Switches between the running sprites as x (a part of the screen's width) changes
    public void run(double x) {
        int frame = (int) (x / STRIDE);
        if (frame != lastRunFrame) {
            Sounds.play("footstep");
            lastRunFrame = frame;
        }
        setImage(RUN[frame % RUN.length]);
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
                setImage(HURT);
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
