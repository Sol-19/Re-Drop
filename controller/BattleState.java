package controller;

import graphics.screens.BattleScreen;
import javafx.scene.layout.Pane;
import javafx.scene.input.KeyCode;

public class BattleState implements GameState {
    private final BattleScreen screen = new BattleScreen();

    @Override
    public Pane getScreen() {
        return screen;
    }

    @Override
    public void handleKey(KeyCode key, GameController game) {
        // Temporary: B leaves the battle until a battle can end by itself
        if (key == KeyCode.B) {
            game.showExploration();
        }
    }
}
