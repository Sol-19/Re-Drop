package graphics.screens;

import graphics.panels.DialougePanel;
import graphics.panels.ExplorationPanel;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;
import story.Line;
import story.StoryScene;

/*
Summary:
The exploration screen. The world fills the screen and the dialogue box
sits on top of it at the bottom.
 */
public class ExplorationScreen extends StackPane {
    private static final Duration FADE_TIME = Duration.seconds(0.5);

    private final ExplorationPanel explorationPanel = new ExplorationPanel();
    private final DialougePanel dialougePanel = new DialougePanel();
    private final Region black = new Region(); // covers the screen during a fade

    public ExplorationScreen() {
        dialougePanel.prefWidthProperty().bind(widthProperty().multiply(0.9));
        dialougePanel.prefHeightProperty().bind(heightProperty().multiply(0.3));
        dialougePanel.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        StackPane.setAlignment(dialougePanel, Pos.BOTTOM_CENTER);
        StackPane.setMargin(dialougePanel, new Insets(0, 0, 20, 0));

        dialougePanel.setVisible(false);

        black.setStyle("-fx-background-color: black;");
        black.setVisible(false);

        getChildren().addAll(explorationPanel, dialougePanel, black);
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

    public void showScene(StoryScene scene) {
        explorationPanel.showScene(scene);
    }

    public void movePlayer(double distance) {
        explorationPanel.movePlayer(distance);
    }

    public void stopPlayer() {
        explorationPanel.stopPlayer();
    }

    public void getUp(Runnable onFinished) {
        explorationPanel.getUp(onFinished);
    }

    public double getPlayerX() {
        return explorationPanel.getPlayerX();
    }

    public void showAhead(String sprite, double x) {
        explorationPanel.showAhead(sprite, x);
    }

    // The box covers the characters, so it only shows while someone is talking
    public void showLine(Line line) {
        dialougePanel.showLine(line);
        dialougePanel.setVisible(true);
    }

    public void hideDialogue() {
        dialougePanel.setVisible(false);
    }

    public boolean isTyping() {
        return dialougePanel.isTyping();
    }

    public void finishTyping() {
        dialougePanel.finishTyping();
    }

    public boolean isTalking() {
        return dialougePanel.isVisible();
    }
}
