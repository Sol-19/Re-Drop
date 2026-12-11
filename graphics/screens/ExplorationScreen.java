package graphics.screens;

import entities.Player;
import graphics.assets.Fonts;
import graphics.panels.exploration.DialoguePanel;
import graphics.panels.exploration.ExplorationPanel;
import graphics.panels.exploration.QuizPanel;
import items.weapons.Weapon;
import java.util.function.Consumer;
import java.util.function.Function;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;
import quiz.Quiz;
import story.Line;
import story.StoryEffect;
import story.StoryScene;

/*
Summary:
The exploration screen. The world fills the screen and the dialogue box
sits on top of it at the bottom. A chest's quiz shows in the middle, over everything.
So does the ending's text, before the screen goes black for good.
 */
public class ExplorationScreen extends StackPane {
    private static final Duration ENDING_TIME = Duration.seconds(3); // how long the ending's text shows before the fade
    private static final String ENDING_STYLE = "-fx-font-family: '" + Fonts.TITLE + "'; -fx-font-size: 64; -fx-text-fill: white;"
            + "-fx-effect: dropshadow(one-pass-box, black, 8, 1, 0, 0);"; // a black outline, so it's readable on any background

    private final ExplorationPanel explorationPanel = new ExplorationPanel();
    private final DialoguePanel dialoguePanel = new DialoguePanel();
    private final QuizPanel quizPanel = new QuizPanel();
    private final Label ending = new Label("To be continued...");
    private final FadePanel black = new FadePanel();

    public ExplorationScreen() {
        setStyle(Fonts.TEXT_STYLE);
        dialoguePanel.prefWidthProperty().bind(widthProperty().multiply(0.9));
        dialoguePanel.prefHeightProperty().bind(heightProperty().multiply(0.16));
        dialoguePanel.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        StackPane.setAlignment(dialoguePanel, Pos.BOTTOM_CENTER);
        StackPane.setMargin(dialoguePanel, new Insets(0, 0, 10, 0));

        dialoguePanel.setVisible(false);
        ending.setStyle(ENDING_STYLE);
        ending.setVisible(false);

        getChildren().addAll(explorationPanel, dialoguePanel, quizPanel, ending, black);
    }

    // Fades to black, runs whenBlack while nothing can be seen, then fades back in
    public void fade(Runnable whenBlack) {
        black.fade(whenBlack);
    }

    // The story is over: the text shows in the middle, then everything fades to black and stays black.
    // whenBlack runs once it's fully black
    public void showEnding(Runnable whenBlack) {
        explorationPanel.faint(); // the last line is her fainting
        ending.setVisible(true);
        explorationPanel.setTalking(true); // so Elowen doesn't disappear
        black.fadeForever(ENDING_TIME, whenBlack);
    }

    public boolean isFading() {
        return black.isFading();
    }

    public void showPlayer(Player player) {
        explorationPanel.showPlayer(player);
    }

    public void setOnWeaponChosen(Consumer<Weapon> action) {
        explorationPanel.setOnWeaponChosen(action);
    }

    public void toggleInventory() {
        explorationPanel.toggleInventory();
    }

    public boolean isInventoryOpen() {
        return explorationPanel.isInventoryOpen();
    }

    public void shineBackpack() {
        explorationPanel.shineBackpack();
    }

    public void showScene(StoryScene scene) {
        explorationPanel.showScene(scene);
    }

    public void movePlayer(double x, int direction) {
        explorationPanel.movePlayer(x, direction);
    }

    public void stopPlayer() {
        explorationPanel.stopPlayer();
    }

    public void getUp(Runnable onFinished) {
        explorationPanel.getUp(onFinished);
    }

    public void showAhead(String sprite, double x) {
        explorationPanel.showAhead(sprite, x);
    }

    // The box covers the characters, so it only shows while someone is talking
    public void showLine(Line line) {
        dialoguePanel.showLine(line);
        dialoguePanel.setVisible(true);
        explorationPanel.setTalking(true);
        explorationPanel.setInventoryEnabled(false);
    }

    // A line's effect. newPlayerX is where the player ends up, as part of the screen's width
    public void playEffect(StoryEffect effect, double newPlayerX) {
        explorationPanel.playEffect(effect, newPlayerX);
    }

    public boolean isPlayingEffect() {
        return explorationPanel.isPlayingEffect();
    }

    public void hideDialogue() {
        dialoguePanel.setVisible(false);
        explorationPanel.setTalking(false);
        explorationPanel.setInventoryEnabled(true);
    }

    public boolean isStreaming() {
        return dialoguePanel.isStreaming();
    }

    public void finishStreaming() {
        dialoguePanel.finishStreaming();
    }

    public boolean isTalking() {
        return dialoguePanel.isVisible();
    }

    // The inventory stays shut while the quiz is open. onAnswered opens the chest and returns what it gave
    public void showQuiz(Quiz quiz, Function<Quiz, String> onAnswered, Runnable onClosed) {
        explorationPanel.setInventoryEnabled(false);
        quizPanel.show(quiz, onAnswered, () -> {
            explorationPanel.setInventoryEnabled(true);
            onClosed.run();
        });
    }

    public boolean isQuizOpen() {
        return quizPanel.isOpen();
    }

    // Closes the quiz once it's answered
    public void closeQuiz() {
        quizPanel.close();
    }
}
