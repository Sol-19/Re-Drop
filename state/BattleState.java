package state;

import abilities.Ability;
import battle.Battle;
import battle.ChimeraBattle;
import battle.Fight;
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
import sounds.Sounds;

/*
Summary:
Connects the battle screen to the fight: a Battle, or a ChimeraBattle for the Chimera.
The screen says what the player did, the fight decides what happens,
and the screen shows the result.
 */
public class BattleState implements GameState, BattleListener {
    private final BattleScreen screen = new BattleScreen();
    private final GameController game;
    private final Player player = Player.getInstance();
    private Fight battle;
    private String monsterSound;
    private String messages = ""; // everything that happened in the latest move

    public BattleState(GameController game) {
        this.game = game;
        // Temporary: skips the fight and counts as a win, for testing
        screen.setOnSkip(game::showExploration);
        screen.setOnAttack(this::attack);
        screen.setOnTryAgain(this::tryAgain);
        screen.setOnVariantTyped(this::changeVariant);
        screen.setOnAbilityTyped(this::changeAbility);
        screen.setOnAbilityTrashed(this::removeAbility);
        screen.setOnMonsterNameClicked(this::selectNextPart);
    }

    // Starts a fight with the monster the player met
    public void startFight(Encounter encounter) {
        battle = encounter.isChimera() ? new ChimeraBattle(player, encounter) : new Battle(player, encounter);
        monsterSound = encounter.isChimera() ? "Chimera" : battle.getMonster().getSpecies().toString();
        Sounds.playMusic(encounter.isChimera() ? "boss" : "battle");
        battle.addListener(this);
        screen.showFighters(player, battle.getMonster());
        screen.setMonsterNameClickable(encounter.isChimera());
        clearMessages();
    }

    private void selectNextPart() {
        if (battle instanceof ChimeraBattle chimera && !battle.isOver()) {
            chimera.selectNextPart();
        }
    }

    // ---- The player's turn: attack, or edit the monster ----

    private void attack() {
        clearMessages();
        if (!battle.canAttack()) {
            onMessage("It floats beyond your reach! Change its form with a Code Block.");
            return;
        }
        screen.playAttack(player.getEquippedWeapon(), this::playerHit, this::finishTurn);
    }

    private void playerHit() {
        Sounds.play("attack/" + player.getEquippedWeapon().getName());
        battle.playerAttack();
    }

    private void changeVariant(String name) {
        edit(() -> battle.changeVariant(name),
                "Your magic reshapes the " + battle.getMonster().getSpecies() + " into its " + name + " form!");
    }

    // Adds an ability if the slot is open
    private void changeAbility(int slot, String name) {
        Monster monster = battle.getMonster();
        Ability old = monster.getAbility(slot);
        if (old == null) {
            edit(() -> battle.addAbility(slot, name), "The power of " + name + " awakens in the " + monster.getSpecies() + "!");
        } else {
            edit(() -> battle.changeAbility(slot, name), old.getName() + " fades, and " + name + " takes its place!");
        }
    }

    private void removeAbility(int slot) {
        if (player.getCodeBlocks() == 0) { // the trash works without dragging a Code Block
            clearMessages();
            onMessage("Your Code Blocks have run out of magic!");
            return;
        }
        Monster monster = battle.getMonster();
        edit(() -> battle.removeAbility(slot),
                "The power of " + monster.getAbility(slot).getName() + " leaves the " + monster.getSpecies() + "!");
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
                checkResult(); // still the player's turn, unless she's stuck now
            }
            case WARNED -> {
                Sounds.play("error");
                screen.askToGlitch(() -> tryEdit(change, message)); // trying it again glitches the monster
            }
            case GLITCHED -> {
                Sounds.play("error");
                onMessage("The spell breaks, and the monster is corrupted!");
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
        Sounds.play("monster/" + monsterSound);
        battle.monsterTurn();
    }

    private void checkResult() {
        if (battle.getResult() == BattleResult.VICTORY) {
            game.showExploration();
        } else if (battle.isOver() || battle.isStuck()) {
            screen.showBattleFailed();
        }
    }

    private void tryAgain() {
        clearMessages();
        Sounds.restartMusic();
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
        // the glitch popup asks the player instead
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
