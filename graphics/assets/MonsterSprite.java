package graphics.assets;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;
import variants.Element;
import variants.Species;
import variants.Variant;

/*
Summary:
A monster's picture, with its idle, hit and attack animations. It faces left, toward the player, unless faceRight() turns it.
A glitched monster flickers in black and purple.
 */
public class MonsterSprite extends ImageView {
    private static final Duration FRAME_TIME = Duration.millis(500); // smaller moves faster
    private static final double SLIME_GAP = 0.4; // the empty space in front of a slime, as part of its sprite's height
    private static final double SLIME_FEET = 63.0 / 64; // where the sprite touches the ground, as part of its height
    private static final double GOLEM_FEET = 61.0 / 69;
    private static final double OTHER_FEET = 60.0 / 64;
    private static final double GOLEM_SCALE = 1.5; // how many times bigger a golem is drawn than the others
    private static final int SHAKES = 8; // even, so it ends where it started

    private Image[] frames;
    private Image hurt;
    private Image attacking;
    private Image windUp; // shown during the lunge, or null to keep idling
    private double gap; // the empty space in front of this monster
    private double feet;
    private double scale = 1;
    private boolean drawnFacingRight;
    private boolean glitched;
    private int current = 0;
    private final Timeline idle = new Timeline(new KeyFrame(FRAME_TIME, e -> nextFrame()));

    public MonsterSprite() {
        setPreserveRatio(true);
        idle.setCycleCount(Animation.INDEFINITE);
    }

    public void show(Variant variant, boolean glitched) {
        Species species = variant.getSpecies();
        // The sprite folders are named after the species and variant, like Wolf/GaleWolf
        String folder = "monsters/" + species + "/" + variant.getName();
        attacking = Sprites.load(folder + "/attack");
        windUp = species == Species.GOLEM ? Sprites.load(folder + "/windup") : null;
        setScale(species == Species.GOLEM ? GOLEM_SCALE : 1);
        double feet = switch (species) {
            case SLIME -> SLIME_FEET;
            case GOLEM -> GOLEM_FEET;
            default -> OTHER_FEET;
        };
        // only the wolves' sprites face right
        load(folder, glitched, species == Species.SLIME ? SLIME_GAP : 0, feet, species == Species.WOLF);
    }

    // Loads the idle and hit frames from a folder
    protected void load(String folder, boolean glitched, double gap, double feet, boolean drawnFacingRight) {
        Image[] idleFrames = {Sprites.load(folder + "/idle1"), Sprites.load(folder + "/idle2")};
        load(idleFrames, Sprites.load(folder + "/hit"), glitched, gap, feet, drawnFacingRight);
    }

    // Starts idling through the given frames
    protected void load(Image[] idleFrames, Image hurt, boolean glitched, double gap, double feet,
                        boolean drawnFacingRight) {
        this.glitched = glitched;
        this.gap = gap;
        this.feet = feet;
        this.drawnFacingRight = drawnFacingRight;
        this.hurt = hurt;
        frames = idleFrames;
        faceLeft();
        resumeIdle();
    }

    // How many times bigger than the player's sprite it's drawn. fitTo() uses it
    protected void setScale(double scale) {
        this.scale = scale;
    }

    public void faceLeft() {
        setScaleX(drawnFacingRight ? -1 : 1);
    }

    public void faceRight() {
        setScaleX(drawnFacingRight ? 1 : -1);
    }

    // Sizes the monster next to a player whose sprite is this tall. Call this again after show(), since some monsters are bigger
    public void fitTo(double playerHeight) {
        setFitHeight(playerHeight * scale);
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
        shake.setOnFinished(e -> resumeIdle());
        shake.play();
    }

    // Waits a moment, lunges at the player, then goes back. Runs onHit when it lands and onFinished once it's back.
    // The element is the attacker's, for a monster whose attack looks different per element
    public void attack(Element element, double distance, Runnable onHit, Runnable onFinished) {
        Timeline attack = new Timeline(
            new KeyFrame(Duration.seconds(1.2), e -> windUp(), new KeyValue(translateXProperty(), 0)),
            new KeyFrame(Duration.seconds(1.5), e -> {
                onHit.run();
                showStill(attacking);
            }, new KeyValue(translateXProperty(), -distance)),
            new KeyFrame(Duration.seconds(1.9), e -> resumeIdle(), new KeyValue(translateXProperty(), -distance)),
            new KeyFrame(Duration.seconds(2.3), e -> onFinished.run(), new KeyValue(translateXProperty(), 0))
        );
        attack.play();
    }

    // Stops idling and holds one frame
    protected void showStill(Image frame) {
        idle.stop();
        showFrame(frame);
    }

    protected void resumeIdle() {
        nextFrame();
        idle.play();
    }

    private void windUp() {
        if (windUp != null) {
            showStill(windUp);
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
