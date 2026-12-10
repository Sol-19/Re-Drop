package state;

import controller.GameController;
import graphics.screens.OutroScreen;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;

/*
Summary:
The game is over: the outro's movie plays with the credits, and the keys do nothing.
 */
public class OutroState implements GameState {
    private final OutroScreen screen = new OutroScreen();

    @Override
    public Pane getScreen() {
        return screen;
    }

    // Starts the outro's movie from the first place
    public void start() {
        screen.play();
    }

    @Override
    public void handleKey(KeyCode key, GameController game) {
        // nothing left to do
    }
}
