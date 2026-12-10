package story;

import java.util.List;

/*
Summary:
How far the player is in the story: the scene, the step and the line of dialogue.
 */
public class StoryProgress {
    private static final List<StoryScene> SCENES = List.of(Act0.CAS, Act0.DUNGEON, Act1.SLIME_ROOM, Act1.WOLF_ROOM,
        Act2.FOREST, Act2.GHOUL_PATH, Act2.GOLEM_PATH, Act3.PARK, Act3.CATHEDRAL);

    private int scene = 0;
    private int step = 0;
    private int line = 0;

    public StoryScene getScene() {
        return SCENES.get(scene);
    }

    // The step the player is heading to or is in, or null after the scene's last one
    public StoryStep getStep() {
        List<StoryStep> steps = getScene().steps();
        return step < steps.size() ? steps.get(step) : null;
    }

    // The line being said, or null after the step's last one
    public Line getLine() {
        List<Line> lines = getStep().lines();
        return line < lines.size() ? lines.get(line) : null;
    }

    public boolean hasNextScene() {
        return scene < SCENES.size() - 1;
    }

    public void nextLine() {
        line++;
    }

    public void nextStep() {
        step++;
        line = 0;
    }

    public void nextScene() {
        scene++;
        step = 0;
        line = 0;
    }
}
