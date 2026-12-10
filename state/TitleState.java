package state;

import controller.GameController;
import graphics.screens.TitleScreen;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;

public class TitleState implements GameState {
    private final TitleScreen screen = new TitleScreen();

    @Override
    public Pane getScreen() {
        return screen;
    }

    @Override
    public void handleKey(KeyCode key, GameController game) {
        if (key == KeyCode.ENTER) {
            screen.stop();
            game.showExploration();
        }
    }
}
