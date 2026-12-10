package story;

import battle.encounters.Encounter;
import java.util.List;
import rewards.Chest;

/*
Summary:
One part of the story. It starts when the player reaches x (a part of the screen's width,
so 0.5 is the middle). The sprite is what the player meets there, or "" for nothing.
It stands at spriteX, which is a little past x unless withSpriteAt() moves it.
With no lines, it ends as soon as the player gets there. The fight starts after the last line, or is null when there's none.
If fadesIn is true, the screen fades to black before the step and its sprite is there when it fades back.
The chest's quiz opens after the last line, or is null when there's none.
A step has a fight or a chest, not both: the chest a monster drops is the next step.
 */
public record StoryStep(double x, String sprite, double spriteX, boolean fadesIn, Encounter fight, Chest chest,
                        List<Line> lines) {
    public static final double SPRITE_GAP = 0.1; // how far past x the sprite stands, so the player stops in front of it

    public StoryStep {
        if (fight != null && chest != null) {
            throw new IllegalArgumentException("A step has a fight or a chest, not both");
        }
    }

    // The sprite stands in front of the player
    public StoryStep(double x, String sprite, Encounter fight, Chest chest, List<Line> lines) {
        this(x, sprite, x + SPRITE_GAP, false, fight, chest, lines);
    }

    // constuctor for Steps without a chest, so the existing scenes don't change
    public StoryStep(double x, String sprite, Encounter fight, List<Line> lines) {
        this(x, sprite, fight, null, lines);
    }

    // The same step with its sprite somewhere else, like behind the player
    public StoryStep withSpriteAt(double newSpriteX) {
        return new StoryStep(x, sprite, newSpriteX, fadesIn, fight, chest, lines);
    }

    // The same step, but the screen fades to black before it
    public StoryStep fadingIn() {
        return new StoryStep(x, sprite, spriteX, true, fight, chest, lines);
    }
}