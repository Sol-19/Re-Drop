package controller;

import graphics.screens.TitleScreen;
import javafx.scene.layout.Pane;
import javafx.scene.input.KeyCode;

public class TitleState implements GameState {
    private final TitleScreen screen = new TitleScreen();

    @Override
    public Pane getScreen() {
        return screen;
    }

    @Override
    public void handleKey(KeyCode key, GameController game) {
        if (key == KeyCode.ENTER) {
            game.showExploration();
        }
    }
}
