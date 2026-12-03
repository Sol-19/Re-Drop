package controller;

import graphics.screens.ExplorationScreen;
import java.util.List;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import story.Act0;
import story.Act1;
import story.StoryScene;
import story.StoryStep;

/*
Summary:
Walking through the story. Left/Right or A/D walks, and Z goes to the next line of dialogue.
 */
public class ExplorationState implements GameState {
    private static final double STEP = 0.01; // part of the screen's width
    private static final List<StoryScene> SCENES = List.of(Act0.CAS, Act0.DUNGEON, Act1.SLIME_ROOM, Act1.WOLF_ROOM);

    private final ExplorationScreen screen = new ExplorationScreen();
    private int sceneIndex = 0;
    private int stepIndex = 0; // the story step the MC is heading to, or is in
    private int lineIndex = 0;

    public ExplorationState() {
        screen.showScene(SCENES.get(sceneIndex));
        checkStory();
    }

    @Override
    public Pane getScreen() {
        return screen;
    }

    @Override
    public void handleKey(KeyCode key, GameController game) {
        if (screen.isFading()) {
            return;
        }
        if (screen.isTalking()) {
            if (key == KeyCode.Z) {
                nextLine(game);
            }
            return; // no walking while someone is talking
        }
        if (key == KeyCode.LEFT || key == KeyCode.A) {
            screen.movePlayer(-STEP);
            checkStory();
        }
        if (key == KeyCode.RIGHT || key == KeyCode.D) {
            screen.movePlayer(STEP);
            checkStory();
        }
    }

    // Shows what's ahead, and starts the dialogue once the MC reaches it
    private void checkStory() {
        List<StoryStep> steps = SCENES.get(sceneIndex).steps();
        if (stepIndex == steps.size()) {
            screen.showAhead("", 0);
            return;
        }
        StoryStep step = steps.get(stepIndex);
        screen.showAhead(step.sprite(), step.x());
        if (screen.getPlayerX() < step.x()) {
            return; // not there yet
        }
        if (step.lines().isEmpty()) {
            finishStep();
        } else {
            lineIndex = 0;
            screen.showLine(step.lines().get(lineIndex));
        }
    }

    private void nextLine(GameController game) {
        StoryStep step = SCENES.get(sceneIndex).steps().get(stepIndex);
        lineIndex++;
        if (lineIndex < step.lines().size()) {
            screen.showLine(step.lines().get(lineIndex));
            return;
        }
        screen.hideDialogue();
        finishStep();
        // Temporary: every fight counts as won, so the next lines are already waiting after it
        if (step.endsInFight()) {
            game.showBattle();
        }
    }

    // Goes to the next step, or fades to the next scene after the last step
    private void finishStep() {
        stepIndex++;
        boolean sceneDone = stepIndex == SCENES.get(sceneIndex).steps().size();
        if (sceneDone && sceneIndex < SCENES.size() - 1) {
            screen.fade(this::startNextScene);
        } else {
            checkStory();
        }
    }

    private void startNextScene() {
        sceneIndex++;
        stepIndex = 0;
        screen.showScene(SCENES.get(sceneIndex));
        checkStory();
    }
}
