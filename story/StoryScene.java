package story;

import java.util.List;

/*
Summary:
One place in the story and its steps, in order. The background is a picture's name in
graphics/assets/backgrounds. Without an inventory, the player's HP, Code Blocks and items are hidden.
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
