package story;

import java.util.List;

/*
Summary:
One place in the story and what happens there, in order. The next scene starts
after the last step. The exit is what stands at the right side of the screen.
If hasInventory is false, the player's HP, Code Blocks and inventory are hidden.
If startsLyingDown is true, the player is on the ground and gets up before the first step.
 */
public record StoryScene(String name, String background, String music, String exit, boolean hasInventory,
                         boolean hasOmnis, boolean startsLyingDown, double startX, List<StoryStep> steps) {

    // Most scenes have an inventory, so they can leave hasInventory out
    public StoryScene(String name, String background, String music, String exit, boolean hasOmnis,
                      boolean startsLyingDown, double startX, List<StoryStep> steps) {
        this(name, background, music, exit, true, hasOmnis, startsLyingDown, startX, steps);
    }
}
