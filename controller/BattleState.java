package controller;

import graphics.screens.BattleScreen;
import javafx.scene.layout.Pane;
import javafx.scene.input.KeyCode;

public class BattleState implements GameState {
    private final BattleScreen screen = new BattleScreen();

    public BattleState(GameController game) {
        // Temporary: skipping counts as a win, until the real battle is connected
        screen.setOnSkip(game::showExploration);
    }

    @Override
    public Pane getScreen() {
        return screen;
    }

    @Override
    public void handleKey(KeyCode key, GameController game) {
        // The battle is played with the mouse
    }
}
