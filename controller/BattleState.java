package controller;

import battle.Battle;
import battle.edits.EditResult;
import battle.encounters.Encounter;
import battle.events.BattleListener;
import battle.events.BattleResult;
import entities.Monster;
import entities.Player;
import graphics.screens.BattleScreen;
import java.util.Random;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;

/*
Summary:
Connects the battle screen to the Battle. The screen says what the player did, the Battle
decides what happens, and the screen shows the result.
 */
public class BattleState implements GameState, BattleListener {
    private static final int SAMPLE_CODE_BLOCKS = 3;

    private final BattleScreen screen = new BattleScreen();
    private Player player;
    private Battle battle;

    public BattleState(GameController game) {
        // Temporary: skipping counts as a win, until attacking is connected
        screen.setOnSkip(game::showExploration);
        screen.setOnVariantTyped(this::changeVariant);
    }

    // Starts a fight with the monster the MC met
    public void startFight(Encounter encounter) {
        // Temporary: a new player every fight, until chests give Code Blocks
        player = new Player();
        player.addCodeBlocks(SAMPLE_CODE_BLOCKS);
        battle = new Battle(player, encounter, new Random());
        battle.addListener(this);
        screen.showFighters(player, battle.getMonster());
        screen.showMessage("");
    }

    private void changeVariant(String name) {
        if (battle.isOver()) {
            return;
        }
        EditResult result = battle.changeVariant(name);
        // An applied edit uses the player's turn
        if (result == EditResult.APPLIED && !battle.isOver()) {
            battle.monsterTurn();
        }
    }

    // ---- What the Battle reports ----

    @Override
    public void onMonsterChanged(Monster monster) {
        screen.showFighters(player, monster);
    }

    @Override
    public void onPlayerChanged(Player player) {
        screen.showFighters(player, battle.getMonster());
    }

    @Override
    public void onMessage(String text) {
        screen.showMessage(text);
    }

    @Override
    public void onWarning(String reason) {
        screen.showMessage("Warning: " + reason + ". One more mistake and the monster glitches!");
    }

    @Override
    public void onBattleEnded(BattleResult result) {
        screen.showMessage("Battle over: " + result);
    }

    // ---- GameState ----

    @Override
    public Pane getScreen() {
        return screen;
    }

    @Override
    public void handleKey(KeyCode key, GameController game) {
        // The battle is played with the mouse
    }
}
