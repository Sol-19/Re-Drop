package state;

import controller.GameController;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;

/*
Summary:
One mode of the game (title, exploring, battle). Each state knows which screen
to show and what the keys do while it is active.
 */
public interface GameState {
    Pane getScreen();

    void handleKey(KeyCode key, GameController game);

    // Does nothing by default: only states that care when a key is let go override it
    default void handleKeyRelease(KeyCode key) {
    }
}
