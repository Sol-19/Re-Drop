package story;

import battle.encounters.Encounter;
import java.util.ArrayList;
import java.util.List;
import rewards.Chest;

/*
Summary:
One part of the story. It starts when the player reaches x (a part of the screen's width).
The sprite is what she meets there, or "" for nothing. After the lines, its fight starts or its
chest's quiz opens; a step has one or the other, or neither.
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

    // For steps without a chest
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