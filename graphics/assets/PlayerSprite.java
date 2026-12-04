package graphics.assets;

import entities.Player;
import items.weapons.Weapon;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

/*
Summary:
The player's picture and her animations. She starts standing and facing right.
The panel showing her decides where she is and how big.
 */
public class PlayerSprite extends ImageView {
    private static final double STRIDE = 0.04;          // how far she runs before the next running sprite
    private static final double LYING_DROP = 20.0 / 64; // moves the lying sprite down 20 pixels, so her body is on the ground
    private static final double ATTACK_STEP = 0.2;      // seconds before the next attack sprite

    private static final Image LYING = Sprites.load("player/defeat");
    private static final Image HURT = Sprites.load("player/hit");
    private static final Image IDLE = Sprites.load("player/idle");
    private static final Image[] RUN = {Sprites.load("player/run1"), Sprites.load("player/run2")};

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
        setTranslateY(0); // back up, if she was lying down
        show(switch (weapon.getName()) {
            case "EarthHammer" -> "hammer-idle";
            case "WaterBow" -> "bow-idle";
            case "WindGauntlet" -> "gauntlet-idle";
            default -> "idle"; // there's no Dagger sprite yet
        });
    }

    // She dashes forward, hits, then goes back. Runs onHit when the weapon lands and onFinished once she's back
    public void attack(Weapon weapon, double distance, Runnable onHit, Runnable onFinished) {
        // The last sprite is the hit
        String[] sprites = switch (weapon.getName()) {
            case "EarthHammer" -> new String[] {"hammer-idle", "hammer-idle", "hammer-attack1", "hammer-attack2"};
            case "WaterBow" -> new String[] {"bow-attack", "bow-attack", "bow-attack", "bow-attack"};
            case "WindGauntlet" -> new String[] {"gauntlet-idle", "gauntlet-idle", "gauntlet-idle", "gauntlet-attack"};
            default -> new String[] {"run1", "run2", "run1", "run2"}; // there's no Dagger sprite yet, so she tackles
        };
        double reach = weapon.getName().equals("WaterBow") ? 0 : distance; // she shoots from where she is

        Timeline attack = new Timeline(
            new KeyFrame(Duration.ZERO, e -> show(sprites[0])),
            new KeyFrame(Duration.seconds(ATTACK_STEP), e -> show(sprites[1])),
            new KeyFrame(Duration.seconds(ATTACK_STEP * 2), e -> show(sprites[2])),
            new KeyFrame(Duration.seconds(ATTACK_STEP * 3), e -> {
                onHit.run();
                show(sprites[3]);
            }, new KeyValue(translateXProperty(), reach)),
            new KeyFrame(Duration.seconds(ATTACK_STEP * 5), e -> hold(weapon), new KeyValue(translateXProperty(), reach)),
            new KeyFrame(Duration.seconds(ATTACK_STEP * 7), e -> onFinished.run(), new KeyValue(translateXProperty(), 0))
        );
        attack.play();
    }

    // Shows that she's hurt for a moment. Then she stands again, or falls if she has no HP left
    public void hit(Player player) {
        show("hit");
        PauseTransition hurt = new PauseTransition(Duration.seconds(0.4));
        hurt.setOnFinished(e -> {
            if (player.isAlive()) {
                hold(player.getEquippedWeapon());
            } else {
                lieDown();
            }
        });
        hurt.play();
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
