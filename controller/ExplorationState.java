package controller;

import graphics.screens.ExplorationScreen;
import javafx.scene.layout.Pane;
import javafx.scene.input.KeyCode;

public class ExplorationState implements GameState {
    private static final double STEP = 0.01; // part of the screen's width

    private final ExplorationScreen screen = new ExplorationScreen();

    @Override
    public Pane getScreen() {
        return screen;
    }

    @Override
    public void handleKey(KeyCode key, GameController game) {
        if (key == KeyCode.LEFT || key == KeyCode.A) {
            screen.movePlayer(-STEP);
        }
        if (key == KeyCode.RIGHT || key == KeyCode.D) {
            screen.movePlayer(STEP);
        }
        // Temporary: B starts a battle until the map can trigger one
        if (key == KeyCode.B) {
            game.showBattle();
        }
        // Temporary: T shows or hides the dialogue box until there is dialogue
        if (key == KeyCode.T) {
            screen.toggleDialogue();
        }
    }
}
