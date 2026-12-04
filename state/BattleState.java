package state;

import battle.Battle;
import battle.edits.EditResult;
import battle.encounters.Encounter;
import battle.events.BattleListener;
import battle.events.BattleResult;
import controller.GameController;
import entities.Monster;
import entities.Player;
import graphics.screens.BattleScreen;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;

/*
Summary:
Connects the battle screen to the Battle. The screen says what the player did, the Battle
decides what happens, and the screen shows the result.
 */
public class BattleState implements GameState, BattleListener {
    private final BattleScreen screen = new BattleScreen();
    private final GameController game;
    private final Player player = Player.getInstance();
    private Battle battle;
    private String messages = ""; // everything that happened in the latest move
    private String warningReason;  // what's wrong with the edit the player tried

    public BattleState(GameController game) {
        this.game = game;
        // Temporary: skips the fight and counts as a win, for testing
        screen.setOnSkip(game::showExploration);
        screen.setOnAttack(this::attack);
        screen.setOnTryAgain(this::tryAgain);
        screen.setOnVariantTyped(name -> {
            battle.resetWarning(); // every wrong name asks first
            changeVariant(name);
        });
    }

    // Starts a fight with the monster the player met
    public void startFight(Encounter encounter) {
        // Temporary: the same fight, but the monster has no abilities
        Encounter noAbilities = new Encounter(encounter.getTitle(), encounter.getRule(), encounter.getVariantName());
        battle = new Battle(player, noAbilities);
        battle.addListener(this);
        screen.showFighters(player, battle.getMonster());
        clearMessages();
    }

    // ---- The player's turn: attack, or change the variant ----

    private void attack() {
        clearMessages();
        if (!battle.canAttack()) {
            onMessage("It floats beyond your reach! Change its variant first.");
            return;
        }
        screen.playAttack(player.getEquippedWeapon(), battle::playerAttack, this::finishTurn);
    }

    private void changeVariant(String name) {
        clearMessages();
        EditResult result = battle.changeVariant(name);
        if (result == EditResult.APPLIED) {
            Monster monster = battle.getMonster();
            onMessage("You reshaped the " + monster.getSpecies() + " into its " + monster.getVariant().getName() + " form!");
        }
        if (result == EditResult.WARNED) {
            screen.askToGlitch(warningReason, () -> changeVariant(name)); // trying it again glitches the monster
        }
        if (result == EditResult.GLITCHED) {
            onMessage("The monster glitched!");
        }
        // A refused edit or a warning is free, so it's still the player's turn
        if (result == EditResult.APPLIED || result == EditResult.GLITCHED) {
            finishTurn();
        }
    }

    // The monster's turn, unless the player just won
    private void finishTurn() {
        if (battle.isOver()) {
            checkResult();
        } else {
            screen.playMonsterAttack(player, this::monsterHit, this::checkResult);
        }
    }

    private void monsterHit() {
        clearMessages(); // so the player's hit and the monster's hit show one at a time
        battle.monsterTurn();
    }

    private void checkResult() {
        if (battle.getResult() == BattleResult.VICTORY) {
            game.showExploration();
        } else if (battle.isOver()) {
            screen.showBattleFailed();
        }
    }

    private void tryAgain() {
        clearMessages();
        battle.retry();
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
        screen.showMessage(messages.strip());
    }

    @Override
    public void onWarning(String reason) {
        warningReason = reason;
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
