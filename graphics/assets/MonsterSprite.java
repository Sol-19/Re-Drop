package graphics.assets;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;
import variants.Species;
import variants.Variant;

/*
Summary:
A monster's picture, with its idle, hit and attack animations. It faces left, toward the player, unless faceRight() turns it.
A glitched monster flickers in black and purple.
 */
public class MonsterSprite extends ImageView {
    private static final Duration FRAME_TIME = Duration.millis(350); // smaller moves faster
    private static final double SLIME_GAP = 0.4; // the empty space in front of a slime, as part of its sprite's height
    private static final double SLIME_FEET = 63.0 / 64; // where the sprite touches the ground, as part of its height
    private static final double GOLEM_FEET = 61.0 / 69;
    private static final double OTHER_FEET = 60.0 / 64;
    private static final int SHAKES = 8; // even, so it ends where it started

    private Image[] frames;
    private Image hurt;
    private Image attacking;
    private Image windUp; // shown during the lunge, or null to keep idling
    private double gap; // the empty space in front of this monster
    private double feet;
    private boolean drawnFacingRight;
    private boolean glitched;
    private int current = 0;
    private final Timeline idle = new Timeline(new KeyFrame(FRAME_TIME, e -> nextFrame()));

    public MonsterSprite() {
        setPreserveRatio(true);
        idle.setCycleCount(Animation.INDEFINITE);
    }

    public void show(Variant variant, boolean glitched) {
        this.glitched = glitched;
        // The sprite folders are named after the species and variant, like Wolf/GaleWolf
        String folder = "monsters/" + variant.getSpecies() + "/" + variant.getName();
        hurt = Sprites.load(folder + "/hit");
        attacking = Sprites.load(folder + "/attack");
        windUp = variant.getSpecies() == Species.GOLEM ? Sprites.load(folder + "/windup") : null;
        frames = new Image[] {Sprites.load(folder + "/idle1"), Sprites.load(folder + "/idle2")};
        gap = variant.getSpecies() == Species.SLIME ? SLIME_GAP : 0;
        feet = switch (variant.getSpecies()) {
            case SLIME -> SLIME_FEET;
            case GOLEM -> GOLEM_FEET;
            default -> OTHER_FEET;
        };
        drawnFacingRight = variant.getSpecies() == Species.WOLF; // only the wolves' sprites face right
        faceLeft();
        nextFrame();
        idle.play();
    }

    public void faceLeft() {
        setScaleX(drawnFacingRight ? -1 : 1);
    }

    public void faceRight() {
        setScaleX(drawnFacingRight ? 1 : -1);
    }

    // How far down the sprite its feet are, so it can stand on the ground
    public double getFeetY() {
        return getFitHeight() * feet;
    }

    // Where the monster's body starts, so the player knows how far to go
    public double getFrontX() {
        return getBoundsInParent().getMinX() + getFitHeight() * gap;
    }

    // Turns red and shakes for a moment
    public void hit() {
        idle.stop();
        setImage(hurt);
        TranslateTransition shake = new TranslateTransition(Duration.millis(50), this);
        shake.setByX(12);
        shake.setAutoReverse(true);
        shake.setCycleCount(SHAKES);
        shake.setOnFinished(e -> {
            nextFrame();
            idle.play();
        });
        shake.play();
    }

    // Waits a moment, lunges at the player, then goes back. Runs onHit when it lands and onFinished once it's back
    public void attack(double distance, Runnable onHit, Runnable onFinished) {
        Timeline attack = new Timeline(
            new KeyFrame(Duration.seconds(1.2), e -> windUp(), new KeyValue(translateXProperty(), 0)),
            new KeyFrame(Duration.seconds(1.5), e -> {
                onHit.run();
                idle.stop();
                showFrame(attacking);
            }, new KeyValue(translateXProperty(), -distance)),
            new KeyFrame(Duration.seconds(1.9), e -> {
                nextFrame();
                idle.play();
            }, new KeyValue(translateXProperty(), -distance)),
            new KeyFrame(Duration.seconds(2.3), e -> onFinished.run(), new KeyValue(translateXProperty(), 0))
        );
        attack.play();
    }

    private void windUp() {
        if (windUp != null) {
            idle.stop();
            showFrame(windUp);
        }
    }

    private void nextFrame() {
        current = (current + 1) % frames.length;
        showFrame(frames[current]);
    }

    private void showFrame(Image frame) {
        setImage(glitched ? GlitchEffect.apply(frame) : frame);
    }
}
