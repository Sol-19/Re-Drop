package state;

import controller.GameController;
import entities.Player;
import graphics.screens.ExplorationScreen;
import items.weapons.Weapon;
import java.util.List;
import javafx.animation.AnimationTimer;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import story.Act0;
import story.Act1;
import story.StoryScene;
import story.StoryStep;

/*
Summary:
Walking through the story. Holding Left/Right or A/D walks, and Z, Space or Enter skips to the next line of dialogue.
I opens and closes the inventory, and Esc closes it.
 */
public class ExplorationState implements GameState {
    private static final double STEP = 0.004; // how far the player walks each frame, as part of the screen's width
    private static final double FARTHEST_X = 0.965; // the player can't walk past this, so she stays on the screen
    private static final List<StoryScene> SCENES = List.of(Act0.CAS, Act0.DUNGEON, Act1.SLIME_ROOM, Act1.WOLF_ROOM);

    private final ExplorationScreen screen = new ExplorationScreen();
    private int sceneIndex = 0;
    private int stepIndex = 0; // the story step the player is heading to, or is in
    private int lineIndex = 0;
    private double playerX; // the player's left side, as part of the screen's width
    private boolean gettingUp = false;
    private int direction = 0; // -1 is left, 1 is right, 0 is standing still

    // While it's running, JavaFX calls handle() about 60 times a second
    private final AnimationTimer walkTimer = new AnimationTimer() {
        @Override
        public void handle(long now) {
            walk();
        }
    };

    public ExplorationState() {
        screen.setOnWeaponChosen(this::equip);
        showScene(SCENES.get(sceneIndex));
        startStep();
    }

    // Call this again whenever the player's HP, Code Blocks or weapons change
    public void showPlayer() {
        screen.showPlayer(Player.getInstance());
    }

    private void equip(Weapon weapon) {
        Player.getInstance().equip(weapon);
        showPlayer();
    }

    @Override
    public Pane getScreen() {
        return screen;
    }

    @Override
    public void handleKey(KeyCode key, GameController game) {
        if (directionOf(key) != 0) {
            direction = directionOf(key); // remembered even when the player can't walk yet
            walkTimer.start();
            return;
        }
        boolean closes = key == KeyCode.ESCAPE && screen.isInventoryOpen();
        if ((key == KeyCode.I || closes) && !screen.isFading()) {
            screen.toggleInventory();
            return;
        }
        boolean skips = key == KeyCode.Z || key == KeyCode.SPACE || key == KeyCode.ENTER;
        if (skips && screen.isTalking() && !screen.isFading() && !screen.isInventoryOpen()) {
            skipDialogue(game);
        }
    }

    private boolean canWalk() {
        return !screen.isTalking() && !screen.isFading() && !screen.isInventoryOpen() && !gettingUp;
    }

    @Override
    public void handleKeyRelease(KeyCode key) {
        // Letting go of the other direction's key shouldn't stop the player
        if (direction != 0 && directionOf(key) == direction) {
            stopWalking();
        }
    }

    private int directionOf(KeyCode key) {
        return switch (key) {
            case LEFT, A -> -1;
            case RIGHT, D -> 1;
            default -> 0;
        };
    }

    private void walk() {
        // If the player switches to another window, the game never hears the key being let go
        if (!screen.getScene().getWindow().isFocused()) {
            stopWalking();
            return;
        }
        if (!canWalk()) {
            stand();
            return; // the player walks again after this if the key is still held
        }
        playerX = Math.clamp(playerX + direction * STEP, 0, FARTHEST_X);
        screen.movePlayer(playerX, direction);
        checkStory();
    }

    private void stopWalking() {
        walkTimer.stop();
        direction = 0;
        stand();
    }

    private void stand() {
        if (!gettingUp) { // otherwise she'd stand up too early
            screen.stopPlayer();
        }
    }

    private void showScene(StoryScene scene) {
        playerX = scene.startX();
        screen.showScene(scene);
    }

    // Shows what's ahead in the story
    private void startStep() {
        List<StoryStep> steps = SCENES.get(sceneIndex).steps();
        if (stepIndex == steps.size()) {
            screen.showAhead("", 0);
            return;
        }
        StoryStep step = steps.get(stepIndex);
        screen.showAhead(step.sprite(), step.x());
        checkStory();
    }

    // Starts the dialogue once the player reaches the next step
    private void checkStory() {
        List<StoryStep> steps = SCENES.get(sceneIndex).steps();
        if (stepIndex == steps.size() || playerX < steps.get(stepIndex).x()) {
            return; // nothing left, or not there yet
        }
        StoryStep step = steps.get(stepIndex);
        if (step.lines().isEmpty()) {
            finishStep();
        } else {
            lineIndex = 0;
            screen.showLine(step.lines().get(lineIndex));
        }
    }

    // The first press shows the whole line, the second one goes to the next line
    private void skipDialogue(GameController game) {
        if (screen.isStreaming()) {
            screen.finishStreaming();
        } else {
            nextLine(game);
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
        if (step.fight() != null) {
            stopWalking(); // the battle gets the keys now, so this never hears the key being let go
            game.showBattle(step.fight());
        }
    }

    // Goes to the next step, or fades to the next scene after the last step
    private void finishStep() {
        stepIndex++;
        boolean sceneDone = stepIndex == SCENES.get(sceneIndex).steps().size();
        if (sceneDone && sceneIndex < SCENES.size() - 1) {
            screen.fade(this::startNextScene);
        } else {
            startStep();
        }
    }

    private void startNextScene() {
        sceneIndex++;
        stepIndex = 0;
        StoryScene scene = SCENES.get(sceneIndex);
        showScene(scene);
        if (scene.startsLyingDown()) {
            gettingUp = true;
            screen.getUp(() -> {
                gettingUp = false;
                startStep();
            });
        } else {
            startStep();
        }
    }
}
