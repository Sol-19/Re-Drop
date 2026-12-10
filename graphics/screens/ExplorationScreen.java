package graphics.screens;

import entities.Player;
import graphics.assets.Fonts;
import graphics.panels.exploration.DialoguePanel;
import graphics.panels.exploration.ExplorationPanel;
import graphics.panels.exploration.QuizPanel;
import items.weapons.Weapon;
import java.util.function.Consumer;
import java.util.function.Function;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;
import quiz.Quiz;
import story.Line;
import story.StoryScene;

/*
Summary:
The exploration screen. The world fills the screen and the dialogue box
sits on top of it at the bottom. A chest's quiz shows in the middle, over everything.
 */
public class ExplorationScreen extends StackPane {
    private static final Duration FADE_TIME = Duration.seconds(0.5);

    private final ExplorationPanel explorationPanel = new ExplorationPanel();
    private final DialoguePanel dialoguePanel = new DialoguePanel();
    private final QuizPanel quizPanel = new QuizPanel();
    private final Region black = new Region(); // covers the screen during a fade

    public ExplorationScreen() {
        setStyle(Fonts.TEXT_STYLE);
        dialoguePanel.prefWidthProperty().bind(widthProperty().multiply(0.9));
        dialoguePanel.prefHeightProperty().bind(heightProperty().multiply(0.16));
        dialoguePanel.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        StackPane.setAlignment(dialoguePanel, Pos.BOTTOM_CENTER);
        StackPane.setMargin(dialoguePanel, new Insets(0, 0, 10, 0));

        dialoguePanel.setVisible(false);

        black.setStyle("-fx-background-color: black;");
        black.setVisible(false);

        getChildren().addAll(explorationPanel, dialoguePanel, quizPanel, black);
    }

    // Fades to black, runs whenBlack while nothing can be seen, then fades back in
    public void fade(Runnable whenBlack) {
        FadeTransition fadeOut = new FadeTransition(FADE_TIME, black);
        fadeOut.setFromValue(0);
        fadeOut.setToValue(1);

        FadeTransition fadeIn = new FadeTransition(FADE_TIME, black);
        fadeIn.setFromValue(1);
        fadeIn.setToValue(0);

        fadeOut.setOnFinished(e -> {
            whenBlack.run();
            fadeIn.play();
        });
        fadeIn.setOnFinished(e -> black.setVisible(false));

        black.setOpacity(0);
        black.setVisible(true);
        fadeOut.play();
    }

    public boolean isFading() {
        return black.isVisible();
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
