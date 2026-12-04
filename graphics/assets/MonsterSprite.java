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
A monster's picture, with its idle, hit and attack animations. It always faces left, toward the player.
A glitched monster flickers in black and purple.
 */
public class MonsterSprite extends ImageView {
    private static final Duration FRAME_TIME = Duration.millis(350); // smaller moves faster
    private static final double SLIME_GAP = 0.4; // the empty space in front of a slime, as part of its sprite's height
    private static final int GLITCH_SPEED = 3; // how many times faster a glitched monster moves
    private static final int SHAKES = 8; // even, so it ends where it started

    private Image[] frames;
    private Image hurt;
    private Image attacking;
    private double gap; // the empty space in front of this monster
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
        Image idle1 = Sprites.load(folder + "/idle1");
        Image idle2 = Sprites.load(folder + "/idle2");
        if (variant.getSpecies() == Species.SLIME) {
            frames = new Image[] {idle1, idle2, Sprites.load(folder + "/idle3"), idle2}; // squashes down, then back up
        } else {
            frames = new Image[] {idle1, idle2};
        }
        gap = variant.getSpecies() == Species.SLIME ? SLIME_GAP : 0;
        setScaleX(variant.getSpecies() == Species.WOLF ? -1 : 1); // only the wolves' sprites face right
        idle.setRate(glitched ? GLITCH_SPEED : 1);
        nextFrame();
        idle.play();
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
            new KeyFrame(Duration.seconds(1.2), new KeyValue(translateXProperty(), 0)),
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

    private void nextFrame() {
        current = (current + 1) % frames.length;
        showFrame(frames[current]);
    }

    private void showFrame(Image frame) {
        setImage(glitched ? GlitchEffect.apply(frame) : frame);
    }
}
