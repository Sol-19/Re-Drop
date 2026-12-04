package graphics.assets;

import items.weapons.Weapon;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

/*
Summary:
The MC's picture and her animations. She starts standing and facing right.
The panel showing her decides where she is and how big.
 */
public class PlayerSprite extends ImageView {
    private static final double STRIDE = 0.04;          // how far she runs before the next running sprite
    private static final double LYING_DROP = 20.0 / 64; // moves the lying sprite down 20 pixels, so her body is on the ground

    private static final Image LYING = Sprites.load("mc/defeat");
    private static final Image HURT = Sprites.load("mc/hit");
    private static final Image IDLE = Sprites.load("mc/idle");
    private static final Image[] RUN = {Sprites.load("mc/run1"), Sprites.load("mc/run2")};

    public PlayerSprite() {
        setPreserveRatio(true);
        stand();
        faceRight();
    }

    public void stand() {
        setImage(IDLE);
    }

    // Stands with the weapon in her hands
    public void hold(Weapon weapon) {
        setImage(Sprites.load(switch (weapon.getName()) {
            case "EarthHammer" -> "mc/hammer-idle";
            case "WaterBow" -> "mc/bow-idle";
            case "WindGauntlet" -> "mc/gauntlet-idle";
            default -> "mc/idle"; // there's no Dagger sprite yet
        }));
    }

    // Switches between the running sprites as x (a part of the screen's width) changes
    public void run(double x) {
        setImage(RUN[(int) (x / STRIDE) % RUN.length]);
    }

    public void faceLeft() {
        setScaleX(1);
    }

    public void faceRight() {
        setScaleX(-1); // the sprites are drawn facing left, so this flips them
    }

    // She lies on the ground for a moment, then gets up. Runs onFinished once she's standing
    public void getUp(Runnable onFinished) {
        setImage(LYING);
        setTranslateY(getFitHeight() * LYING_DROP);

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
