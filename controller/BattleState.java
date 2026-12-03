package controller;

import battle.encounters.Encounter;
import entities.Player;
import graphics.screens.BattleScreen;
import javafx.scene.layout.Pane;
import javafx.scene.input.KeyCode;

public class BattleState implements GameState {
    private final BattleScreen screen = new BattleScreen();

    public BattleState(GameController game) {
        // Temporary: skipping counts as a win, until the real battle is connected
        screen.setOnSkip(game::showExploration);
    }

    // Shows the monster the MC met
    public void startFight(Encounter encounter) {
        // Temporary: a new player every fight, until the real battle is connected
        screen.showFighters(new Player(), encounter.createMonster());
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
