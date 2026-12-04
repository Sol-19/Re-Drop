package state;

import abilities.Ability;
import battle.Battle;
import battle.edits.EditResult;
import battle.encounters.Encounter;
import battle.events.BattleListener;
import battle.events.BattleResult;
import controller.GameController;
import entities.Monster;
import entities.Player;
import graphics.screens.BattleScreen;
import java.util.function.Supplier;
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
        screen.setOnVariantTyped(this::changeVariant);
        screen.setOnAbilityTyped(this::changeAbility);
        screen.setOnAbilityTrashed(this::removeAbility);
    }

    // Starts a fight with the monster the player met
    public void startFight(Encounter encounter) {
        battle = new Battle(player, encounter);
        battle.addListener(this);
        screen.showFighters(player, battle.getMonster());
        clearMessages();
    }

    // ---- The player's turn: attack, or edit the monster ----

    private void attack() {
        clearMessages();
        if (!battle.canAttack()) {
            onMessage("It floats beyond your reach! Change its variant first.");
            return;
        }
        screen.playAttack(player.getEquippedWeapon(), battle::playerAttack, this::finishTurn);
    }

    private void changeVariant(String name) {
        edit(() -> battle.changeVariant(name),
                "You reshaped the " + battle.getMonster().getSpecies() + " into its " + name + " form!");
    }

    // Adds an ability if the slot is open
    private void changeAbility(int slot, String name) {
        Monster monster = battle.getMonster();
        Ability old = monster.getAbility(slot);
        if (old == null) {
            edit(() -> battle.addAbility(slot, name), "The " + monster.getSpecies() + " gained the power of " + name + "!");
        } else {
            edit(() -> battle.changeAbility(slot, name), "The power of " + old.getName() + " became " + name + "!");
        }
    }

    private void removeAbility(int slot) {
        if (player.getCodeBlocks() == 0) { // the trash works without dragging a Code Block
            clearMessages();
            onMessage("You have no Code Blocks left!");
            return;
        }
        Monster monster = battle.getMonster();
        edit(() -> battle.removeAbility(slot),
                "The " + monster.getSpecies() + " lost the power of " + monster.getAbility(slot).getName() + "!");
    }

    // The message shows if the edit works
    private void edit(Supplier<EditResult> change, String message) {
        battle.resetWarning(); // every wrong edit asks first
        tryEdit(change, message);
    }

    private void tryEdit(Supplier<EditResult> change, String message) {
        clearMessages();
        switch (change.get()) {
            case APPLIED -> {
                onMessage(message);
                finishTurn();
            }
            case WARNED -> screen.askToGlitch(warningReason, () -> tryEdit(change, message)); // trying it again glitches the monster
            case GLITCHED -> {
                onMessage("The monster glitched!");
                finishTurn();
            }
            case REFUSED -> { } // free, so it's still the player's turn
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
        } else if (battle.isOver() || isStuck()) {
            screen.showBattleFailed();
        }
    }

    // The monster is out of reach and there are no Code Blocks left to change it
    private boolean isStuck() {
        return !battle.canAttack() && player.getCodeBlocks() == 0;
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
