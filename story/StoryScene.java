package story;

import java.util.List;

/*
Summary:
One place in the story and what happens there, in order. The next scene starts
after the last step. The background is a picture's name in graphics/assets/backgrounds. The exit is what stands at the right side of the screen.
If hasInventory is false, the player's HP, Code Blocks and inventory are hidden.
If startsLyingDown is true, the player is on the ground and gets up before the first step.
The scenery (bushes and such) stays on the ground for the whole scene.
 */
public record StoryScene(String name, String background, String music, String exit, boolean hasInventory,
                         boolean hasOmnis, boolean startsLyingDown, double startX, List<StoryStep> steps,
                         List<Scenery> scenery) {

    public StoryScene(String name, String background, String music, String exit, boolean hasInventory,
                      boolean hasOmnis, boolean startsLyingDown, double startX, List<StoryStep> steps) {
        this(name, background, music, exit, hasInventory, hasOmnis, startsLyingDown, startX, steps, List.of());
    }

    // Most scenes have an inventory, so they can leave hasInventory out
    public StoryScene(String name, String background, String music, String exit, boolean hasOmnis,
                      boolean startsLyingDown, double startX, List<StoryStep> steps) {
        this(name, background, music, exit, true, hasOmnis, startsLyingDown, startX, steps);
    }

    public StoryScene withScenery(Scenery... newScenery) {
        return new StoryScene(name, background, music, exit, hasInventory, hasOmnis, startsLyingDown, startX, steps,
                List.of(newScenery));
    }
}
