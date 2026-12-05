package story;

import battle.encounters.Encounter;
import java.util.List;
import rewards.Chest;

/*
Summary:
One part of the story. It starts when the player reaches x (a part of the screen's width,
so 0.5 is the middle). The sprite is what stands in front of the player, or "" for nothing.
With no lines, it ends as soon as the player gets there. The fight starts after the last line, or is null when there's none.
The chest's quiz opens after the last line, or is null when there's none.
A step has a fight or a chest, not both: the chest a monster drops is the next step.
 */
public record StoryStep(double x, String sprite, Encounter fight, Chest chest, List<Line> lines) {
    public StoryStep {
        if (fight != null && chest != null) {
            throw new IllegalArgumentException("A step has a fight or a chest, not both");
        }
    }

    // constuctor for Steps without a chest, so the existing scenes don't change
    public StoryStep(double x, String sprite, Encounter fight, List<Line> lines) {
        this(x, sprite, fight, null, lines);
    }
}