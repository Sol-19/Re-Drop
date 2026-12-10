package story;

import battle.encounters.Encounter;
import java.util.ArrayList;
import java.util.List;
import rewards.Chest;

/*
Summary:
One part of the story. It starts when the player reaches x (a part of the screen's width,
so 0.5 is the middle). The sprite is what the player meets there, or "" for nothing.
It stands at spriteX, which is a little past x unless withSpriteAt() moves it.
With no lines, it ends as soon as the player gets there. The fight starts after the last line, or is null when there's none.
If fadesIn is true, the screen fades to black before the step and its sprite is there when it fades back.
The chest says its question after the step's own lines, then its quiz opens. It's null when there's none.
A step has a fight or a chest, not both: the chest a monster drops is the next step.
 */
public record StoryStep(double x, String sprite, double spriteX, boolean fadesIn, Encounter fight, Chest chest,
                        List<Line> lines) {
    public static final double SPRITE_GAP = 0.1; // how far past x the sprite stands, so the player stops in front of it
    public static final double EXIT = 0.95; // where the player leaves an area, almost at the right side of the screen

    public StoryStep {
        if (fight != null && chest != null) {
            throw new IllegalArgumentException("A step has a fight or a chest, not both");
        }
    }

    // The sprite stands in front of the player
    public StoryStep(double x, String sprite, Encounter fight, Chest chest, List<Line> lines) {
        this(x, sprite, x + SPRITE_GAP, false, fight, chest, chest == null ? lines : addQuestion(lines, chest));
    }

    // The question's quoted rows are the chest speaking, and the others tell what happens
    private static List<Line> addQuestion(List<Line> lines, Chest chest) {
        List<Line> all = new ArrayList<>(lines);
        for (String row : chest.getQuestion().promptRows()) {
            all.add(new Line(row.startsWith("\"") ? "Chest" : "", row));
        }
        return List.copyOf(all);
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