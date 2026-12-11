package state;

import controller.GameController;
import entities.Player;
import graphics.screens.ExplorationScreen;
import items.weapons.Weapon;
import javafx.animation.AnimationTimer;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import quiz.Quiz;
import rewards.Chest;
import sounds.Sounds;
import story.Line;
import story.StoryEffect;
import story.StoryProgress;
import story.StoryStep;

/*
Summary:
Walking through the story. Holding Left/Right or A/D walks, and Z, Space or Enter skips to the next line of dialogue.
I opens and closes the inventory, and Esc closes it.
At a chest, its quiz opens; after the answer, Z, Space or Enter (or Continue) goes on.
A line's effect (like the Chimera throwing the player back) has to finish before the next line.
 */
public class ExplorationState implements GameState {
    private static final double SPEED = 0.24; // how far the player walks each second, as part of the screen's width
    private static final double FARTHEST_X = 0.965; // the player can't walk past this, so she stays on the screen

    private final ExplorationScreen screen = new ExplorationScreen();
    private final StoryProgress story = new StoryProgress();
    private double playerX; // the player's left side, as part of the screen's width
    private boolean gettingUp = false;
    private int direction = 0; // -1 is left, 1 is right, 0 is standing still
    private long lastTick = 0;
    private Runnable onEnding = () -> { }; // what happens once the story is over and the screen is black

    // While it's running, JavaFX calls handle() once per screen refresh (60, 144... times a second)
    private final AnimationTimer walkTimer = new AnimationTimer() {
        @Override
        public void handle(long now) {
            double seconds = lastTick == 0 ? 0 : (now - lastTick) / 1_000_000_000.0;
            lastTick = now;
            walk(seconds);
        }
    };

    public ExplorationState() {
        screen.setOnWeaponChosen(this::equip);
        showScene();
        startStep();
    }

    // Call this again whenever the player's HP, Code Blocks or weapons change
    public void showPlayer() {
        screen.showPlayer(Player.getInstance());
    }

    // action runs once the story is over and the screen has gone black
    public void setOnEnding(Runnable action) {
        onEnding = action;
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
        boolean skips = key == KeyCode.Z || key == KeyCode.SPACE || key == KeyCode.ENTER;
        if (screen.isQuizOpen()) { // only an answer, then Continue, gets out of the quiz
            if (skips) {
                screen.closeQuiz();
            }
            return;
        }
        boolean closes = key == KeyCode.ESCAPE && screen.isInventoryOpen();
        if ((key == KeyCode.I || closes) && !screen.isFading()) {
            screen.toggleInventory();
            return;
        }
        if (skips && screen.isTalking() && !screen.isFading() && !screen.isInventoryOpen() && !screen.isPlayingEffect()) {
            skipDialogue(game);
        }
    }

    private boolean canWalk() {
        return !screen.isTalking() && !screen.isFading() && !screen.isInventoryOpen() && !screen.isQuizOpen() && !gettingUp;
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

    private void walk(double seconds) {
        // If the player switches to another window, the game never hears the key being let go
        if (!screen.getScene().getWindow().isFocused()) {
            stopWalking();
            return;
        }
        if (!canWalk()) {
            stand();
            return; // the player walks again after this if the key is still held
        }
        playerX = Math.clamp(playerX + direction * SPEED * seconds, 0, FARTHEST_X);
        screen.movePlayer(playerX, direction);
        checkStory();
    }

    private void stopWalking() {
        walkTimer.stop();
        lastTick = 0;
        direction = 0;
        stand();
    }

    private void stand() {
        if (!gettingUp) { // otherwise she'd stand up too early
            screen.stopPlayer();
        }
    }

    private void showScene() {
        playerX = story.getScene().startX();
        screen.showScene(story.getScene());
        playSceneMusic();
    }

    public void playSceneMusic() {
        Sounds.playMusic(story.getScene().music());
    }

    // Shows what's ahead in the story
    private void startStep() {
        StoryStep step = story.getStep();
        screen.showAhead(step.sprite(), step.spriteX());
        checkStory();
    }

    // Starts the dialogue once the player reaches the next step
    private void checkStory() {
        StoryStep step = story.getStep();
        if (step == null || playerX < step.x()) {
            return; // nothing left, or not there yet
        }
        if (step.lines().isEmpty()) {
            finishStep();
        } else {
            showLine(story.getLine());
        }
    }

    // Shows the line and starts its effect. A throw moves the player back, but never off the screen
    private void showLine(Line line) {
        screen.showLine(line);
        if (line.effect() == StoryEffect.PLAYER_THROWN) {
            playerX = Math.max(0, playerX - line.effect().getDistance());
        }
        screen.playEffect(line.effect(), playerX);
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
        StoryStep step = story.getStep();
        giveCodeBlocks(story.getLine());
        story.nextLine();
        if (story.getLine() != null) {
            showLine(story.getLine());
            return;
        }
        screen.hideDialogue();
        if (step.chest() != null) {
            openChest(step.chest()); // the step ends when the quiz is closed
            return;
        }
        if (step.fight() == null) {
            finishStep();
            return;
        }
        stopWalking(); // the battle gets the keys now, so this never hears the key being let go
        // The player only leaves a fight by winning, so the story moves on while the screen is black
        game.showBattle(step.fight(), story.getScene().background(), this::finishStep);
    }

    // The chest's quiz. Right or wrong, the chest gives its reward; then the story goes on
    private void openChest(Chest chest) {
        stopWalking();
        screen.showQuiz(chest.newQuiz(), quiz -> takeReward(chest, quiz), this::finishStep);
    }

    // Opens the chest for the answered quiz and returns what it gave, e.g. "Earth Hammer + 3 Code Blocks"
    private String takeReward(Chest chest, Quiz quiz) {
        Player player = Player.getInstance();
        int weaponsBefore = player.getWeapons().size();
        String reward = chest.open(quiz, player);
        showPlayer();
        if (player.getWeapons().size() > weaponsBefore) {
            screen.shineBackpack();
        }
        return reward;
    }

    // Runs once per line, when the player moves past it, so a gift is never given twice
    private void giveCodeBlocks(Line line) {
        if (line.givesCodeBlocks()) {
            Player.getInstance().addCodeBlocks(line.codeBlocks());
            showPlayer();
        }
    }

    // Goes to the next step (through a fade if it has one). After the last step, fades to the next scene or ends the game
    private void finishStep() {
        story.nextStep();
        if (story.getStep() == null) {
            if (story.hasNextScene()) {
                screen.fade(this::startNextScene);
            } else {
                screen.showEnding(onEnding);
            }
        } else if (story.getStep().fadesIn()) {
            screen.fade(this::startStep);
        } else {
            startStep();
        }
    }

    private void startNextScene() {
        story.nextScene();
        showScene();
        if (story.getScene().startsLyingDown()) {
            gettingUp = true;
            StoryStep first = story.getStep();
            screen.showAhead(first.sprite(), first.spriteX());
            screen.getUp(() -> {
                gettingUp = false;
                startStep();
            });
        } else {
            startStep();
        }
    }
}
