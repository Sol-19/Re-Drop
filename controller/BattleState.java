package controller;

import battle.Battle;
import battle.edits.EditResult;
import battle.encounters.Encounter;
import battle.encounters.Encounters;
import battle.events.BattleListener;
import battle.events.BattleResult;
import entities.Monster;
import entities.Player;
import graphics.screens.BattleScreen;
import items.weapons.EarthHammer;
import items.weapons.Weapon;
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
    private final GameController game;
    private Player player;
    private Battle battle;
    private String messages = ""; // everything that happened since the player's last move

    public BattleState(GameController game) {
        this.game = game;
        // Temporary: skips the fight and counts as a win, for testing
        screen.setOnSkip(game::showExploration);
        screen.setOnAttack(this::attack);
        screen.setOnVariantTyped(this::changeVariant);
    }

    // Starts a fight with the monster the MC met
    public void startFight(Encounter encounter) {
        // Temporary: a new player every fight, until chests give Code Blocks and weapons
        player = new Player();
        player.addCodeBlocks(SAMPLE_CODE_BLOCKS);
        if (encounter == Encounters.E2) {
            Weapon hammer = new EarthHammer(); // from the slime's chest
            player.addWeapon(hammer);
            player.equip(hammer);
        }

        // Temporary: the same fight, but the monster has no abilities
        Encounter noAbilities = new Encounter(encounter.getTitle(), encounter.getRule(), encounter.getVariantName());
        battle = new Battle(player, noAbilities, new Random());
        battle.addListener(this);
        screen.showFighters(player, battle.getMonster());
        clearMessages();
    }

    // ---- The player's turn: attack, or change the variant ----

    private void attack() {
        clearMessages();
        if (!battle.canAttack()) {
            onMessage("It's floating out of reach! Change its variant first.");
            return;
        }
        battle.playerAttack();
        finishTurn();
    }

    private void changeVariant(String name) {
        clearMessages();
        EditResult result = battle.changeVariant(name);
        // A refused edit or a warning is free, so it's still the player's turn
        if (result == EditResult.APPLIED || result == EditResult.GLITCHED) {
            finishTurn();
        }
    }

    // The monster's turn, then what happens if someone won
    private void finishTurn() {
        if (!battle.isOver()) {
            battle.monsterTurn();
        }
        if (battle.getResult() == BattleResult.VICTORY) {
            game.showExploration();
        } else if (battle.isOver()) {
            battle.retry();
            onMessage("You lost! The fight starts over.");
        }
    }

    private void clearMessages() {
        messages = "";
        screen.showMessage(messages);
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
        messages += text + "\n";
        screen.showMessage(messages);
    }

    @Override
    public void onWarning(String reason) {
        onMessage("Warning: " + reason + ". One more mistake and the monster glitches!");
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
