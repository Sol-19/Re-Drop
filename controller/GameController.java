package controller;

import battle.encounters.Encounter;
import entities.Player;
import items.weapons.EarthHammer;
import javafx.scene.Scene;
import state.BattleState;
import state.ExplorationState;
import state.GameState;
import state.TitleState;

/*
Summary:
Controls which screen is showing. It keeps the current GameState, shows that
state's screen, and passes every key press to it.
 */
public class GameController {
    private static final int WIDTH = 1280;
    private static final int HEIGHT = 720;
    private static final int STARTING_CODE_BLOCKS = 5;

    // Created once, so a screen keeps its contents when the player comes back to it
    private final GameState title = new TitleState();
    private final ExplorationState exploration = new ExplorationState();
    private final BattleState battle = new BattleState(this);

    private final Scene scene;
    private GameState current = title;

    public GameController() {
        // Temporary: the player starts with these until chests give them
        Player.getInstance().addCodeBlocks(STARTING_CODE_BLOCKS);
        Player.getInstance().addWeapon(new EarthHammer());

        scene = new Scene(current.getScreen(), WIDTH, HEIGHT);
        scene.setOnKeyPressed(e -> current.handleKey(e.getCode(), this));
        scene.setOnKeyReleased(e -> current.handleKeyRelease(e.getCode()));
    }

    public Scene getScene() {
        return scene;
    }

    public void showExploration() {
        exploration.showPlayer(); // the last battle may have changed it
        changeState(exploration);
    }

    public void showBattle(Encounter encounter) {
        battle.startFight(encounter);
        changeState(battle);
    }

    private void changeState(GameState next) {
        current = next;
        scene.setRoot(next.getScreen());
    }
}
