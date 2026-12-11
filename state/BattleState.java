package state;

import abilities.Ability;
import battle.ChimeraBattle;
import battle.Fight;
import battle.edits.EditResult;
import battle.encounters.Encounter;
import battle.events.BattleListener;
import battle.events.BattleResult;
import controller.GameController;
import entities.ChimeraPart;
import entities.Monster;
import entities.Player;
import graphics.screens.BattleScreen;
import items.weapons.Weapon;
import java.util.function.Supplier;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import sounds.Sounds;

/*
Summary:
Connects the battle screen to the fight the encounter starts.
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
        screen.setOnSkip(this::skip);
        screen.setOnAttack(this::attack);
        screen.setOnTryAgain(this::tryAgain);
        screen.setOnWeaponChosen(this::equip);
        screen.setOnVariantTyped(this::changeVariant);
        screen.setOnAbilityTyped(this::changeAbility);
        screen.setOnAbilityTrashed(this::removeAbility);
        screen.setOnMonsterNameClicked(this::selectNextTarget);
    }

    // Starts a fight with the monster the player met, in front of the background of the scene she met it in
    public void startFight(Encounter encounter, String background) {
        battle = encounter.startFight(player);
        monsterSound = battle.getEnemyName();
        screen.meetEnemy(battle.getEnemyName());
        Sounds.playMusic(encounter.getMusic());
        battle.addListener(this);
        screen.showBackground(background);
        screen.useChimeraSprite(battle.canSelectTarget());
        if (battle instanceof ChimeraBattle chimeraBattle) {
            for (ChimeraPart part : ChimeraPart.values()) {
                screen.showChimeraPart(part, chimeraBattle.getPart(part).getElement());
            }
        }
        showFighters(battle.getMonster());
        screen.setMonsterNameClickable(battle.canSelectTarget());
        clearMessages();
    }

    private void selectNextTarget() {
        if (!battle.isOver()) {
            battle.selectNextTarget();
        }
    }

    // ---- The player's turn: attack, or edit the monster ----

    private void attack() {
        clearMessages();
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
            case APPLIED -> onMessage(message); // still the player's turn
            case WARNED -> {
                Sounds.play("error");
                screen.askToGlitch(() -> tryEdit(change, message)); // trying it again glitches the monster
            }
            case GLITCHED -> {
                Sounds.play("glitch");
                screen.showErrors();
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
            screen.playMonsterAttack(player, battle.getAttacker().getElement(), this::monsterHit, this::checkResult);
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
        } else if (battle.isOver()) {
            screen.showBattleFailed(player);
        }
    }

    // Temporary: skips the fight and counts as a win, for testing. The player's HP is refilled like after a real win
    private void skip() {
        player.setHealthPoints(player.getMaxHealthPoints());
        game.showExploration();
    }

    // After a loss: the next attempt uses this weapon
    private void equip(Weapon weapon) {
        player.equip(weapon);
        screen.showBattleFailed(player);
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
        showFighters(monster);
    }

    @Override
    public void onPartChanged(ChimeraPart part, Monster monster) {
        screen.showChimeraPart(part, monster.getElement());
    }

    @Override
    public void onPlayerChanged(Player player) {
        showFighters(battle.getMonster());
    }

    private void showFighters(Monster monster) {
        screen.showFighters(player, monster, className(monster));
    }

    // How the terminal names the monster: Ghoul_01, or ChimeraUpperBody for the Chimera's picked part
    private String className(Monster monster) {
        if (battle instanceof ChimeraBattle chimeraBattle) {
            return "Chimera" + chimeraBattle.getSelectedPart().getCodeName();
        }
        return monster.getSpecies() + "_01";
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
