package story;

import java.util.List;

/*
Summary:
One place in the story and what happens there, in order. The next scene starts
after the last step. The background is a picture's name in graphics/assets/backgrounds.
If hasInventory is false, the player's HP, Code Blocks and inventory are hidden.
If startsLyingDown is true, the player is on the ground and gets up before the first step.
The scenery (bushes and such) stays on the ground for the whole scene.
The playerSize is her sprite's height, as part of the screen's height. Everything else in the scene is drawn to match her.
 */
public record StoryScene(String name, String background, String music, boolean hasInventory,
                         boolean hasOmnis, boolean startsLyingDown, double startX, List<StoryStep> steps,
                         List<Scenery> scenery, double playerSize) {
    private static final double DEFAULT_PLAYER_SIZE = 0.2;

    public StoryScene(String name, String background, String music, boolean hasInventory,
                      boolean hasOmnis, boolean startsLyingDown, double startX, List<StoryStep> steps) {
        this(name, background, music, hasInventory, hasOmnis, startsLyingDown, startX, steps, List.of(),
                DEFAULT_PLAYER_SIZE);
    }

    // Most scenes have an inventory, so they can leave hasInventory out
    public StoryScene(String name, String background, String music, boolean hasOmnis,
                      boolean startsLyingDown, double startX, List<StoryStep> steps) {
        this(name, background, music, true, hasOmnis, startsLyingDown, startX, steps);
    }

    public StoryScene withScenery(Scenery... newScenery) {
        return new StoryScene(name, background, music, hasInventory, hasOmnis, startsLyingDown, startX, steps,
                List.of(newScenery), playerSize);
    }

    // For a background whose doors and such are too big for the usual size
    public StoryScene withPlayerSize(double newPlayerSize) {
        return new StoryScene(name, background, music, hasInventory, hasOmnis, startsLyingDown, startX, steps,
                scenery, newPlayerSize);
    }
}
