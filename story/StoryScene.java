package story;

import java.util.List;

/*
Summary:
One place in the story and what happens there, in order. The next scene starts
after the last step. The background is a picture's name in graphics/assets/backgrounds.
If hasInventory is false, the player's HP, Code Blocks and inventory are hidden.
If startsLyingDown is true, the player is on the ground and gets up before the first step.
The first step's sprite is already there while she lies down.
The scenery (bushes and such) stays on the ground for the whole scene.
If hasElowen is true, Elowen stands behind the player whenever there's dialogue.
 */
public record StoryScene(String name, String background, String music, boolean hasInventory,
                         boolean hasOmnis, boolean startsLyingDown, double startX, List<StoryStep> steps,
                         List<Scenery> scenery, boolean hasElowen) {
    public StoryScene(String name, String background, String music, boolean hasInventory,
                      boolean hasOmnis, boolean startsLyingDown, double startX, List<StoryStep> steps) {
        this(name, background, music, hasInventory, hasOmnis, startsLyingDown, startX, steps, List.of(), false);
    }

    // Most scenes have an inventory, so they can leave hasInventory out
    public StoryScene(String name, String background, String music, boolean hasOmnis,
                      boolean startsLyingDown, double startX, List<StoryStep> steps) {
        this(name, background, music, true, hasOmnis, startsLyingDown, startX, steps);
    }

    public StoryScene withScenery(Scenery... newScenery) {
        return new StoryScene(name, background, music, hasInventory, hasOmnis, startsLyingDown, startX, steps,
                List.of(newScenery), hasElowen);
    }

    // The same scene, with Elowen traveling with the player
    public StoryScene withElowen() {
        return new StoryScene(name, background, music, hasInventory, hasOmnis, startsLyingDown, startX, steps,
                scenery, true);
    }
}
