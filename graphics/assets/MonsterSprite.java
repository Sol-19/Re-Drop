package graphics.assets;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;
import variants.Species;
import variants.Variant;

/*
Summary:
A monster's picture, with its idle animation. It always faces left, toward the MC.
 */
public class MonsterSprite extends ImageView {
    private static final Duration FRAME_TIME = Duration.millis(350); // smaller moves faster

    private Image[] frames;
    private int current = 0;
    private final Timeline idle = new Timeline(new KeyFrame(FRAME_TIME, e -> nextFrame()));

    public MonsterSprite() {
        setPreserveRatio(true);
        idle.setCycleCount(Animation.INDEFINITE);
    }

    public void show(Variant variant) {
        // The sprite folders are named after the species and variant, like Wolf/GaleWolf
        String path = "monsters/" + variant.getSpecies() + "/" + variant.getName() + "/idle";
        Image idle1 = Sprites.load(path + 1);
        Image idle2 = Sprites.load(path + 2);
        if (variant.getSpecies() == Species.SLIME) {
            frames = new Image[] {idle1, idle2, Sprites.load(path + 3), idle2}; // squashes down, then back up
        } else {
            frames = new Image[] {idle1, idle2};
        }
        setScaleX(variant.getSpecies() == Species.WOLF ? -1 : 1); // only the wolves' sprites face right
        nextFrame();
        idle.play();
    }

    private void nextFrame() {
        current = (current + 1) % frames.length;
        setImage(frames[current]);
    }
}
