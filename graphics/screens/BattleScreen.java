package graphics.screens;

import entities.ChimeraPart;
import entities.Monster;
import entities.Player;
import graphics.assets.Fonts;
import graphics.panels.battle.BattleFailedPanel;
import graphics.panels.battle.BattlePanel;
import graphics.panels.battle.ErrorSpam;
import graphics.panels.battle.GlitchWarningPanel;
import graphics.panels.battle.OmnisPagePanel;
import graphics.panels.battle.PlayerControlPanel;
import items.weapons.Weapon;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import variants.Element;

/*
Summary:
The battle screen. The arena takes most of the height, and the bottom row
holds Decisions, Terminal and Omnis side by side. The Omnis page, the glitch warning,
the battle failed screen and the error windows show on top of everything.
 */
public class BattleScreen extends StackPane {
    private static final double ARENA_HEIGHT = 0.6; // part of the screen's height

    private final BattlePanel battlePanel = new BattlePanel();
    private final PlayerControlPanel playerControlPanel = new PlayerControlPanel();
    private final OmnisPagePanel omnisPagePanel = new OmnisPagePanel();
    private final GlitchWarningPanel glitchWarningPanel = new GlitchWarningPanel();
    private final BattleFailedPanel battleFailedPanel = new BattleFailedPanel();
    private final ErrorSpam errorSpam = new ErrorSpam();

    public BattleScreen() {
        setStyle(Fonts.TEXT_STYLE); // everything inside uses this font and size unless it sets its own
        battlePanel.prefHeightProperty().bind(heightProperty().multiply(ARENA_HEIGHT));

        VBox.setVgrow(playerControlPanel, Priority.ALWAYS);
        playerControlPanel.setOnOpenOmnis(omnisPagePanel::open);

        getChildren().addAll(new VBox(battlePanel, playerControlPanel),
                omnisPagePanel, glitchWarningPanel, battleFailedPanel, errorSpam);
    }

    // Gives Omnis a page for the monster being fought. A new page makes the book shine
    public void meetEnemy(String enemyName) {
        boolean isNewEntry = omnisPagePanel.meet(enemyName);
        if (isNewEntry) {
            playerControlPanel.shineOmnis();
        }
    }

    // The class name is how the terminal names the monster
    public void showFighters(Player player, Monster monster, String className) {
        battlePanel.showFighters(player, monster);
        playerControlPanel.showFighters(player, monster, className);
    }

    // The player can't do anything until an attack is finished
    public void playAttack(Weapon weapon, Runnable onHit, Runnable onFinished) {
        lock();
        battlePanel.playAttack(weapon, onHit, () -> unlock(onFinished));
    }

    // The element is the attacker's
    public void playMonsterAttack(Player player, Element element, Runnable onHit, Runnable onFinished) {
        lock();
        battlePanel.playMonsterAttack(player, element, onHit, () -> unlock(onFinished));
    }

    public void showBackground(String name) {
        battlePanel.showBackground(name);
    }

    public void useChimeraSprite(boolean chimera) {
        battlePanel.useChimeraSprite(chimera);
    }

    public void showChimeraPart(ChimeraPart part, Element element) {
        battlePanel.showChimeraPart(part, element);
    }

    private void lock() {
        setMouseTransparent(true); // ignores clicks and drags
        requestFocus();            // so Enter can't send a name that's still being typed
    }

    private void unlock(Runnable next) {
        setMouseTransparent(false);
        next.run();
    }

    public void showBattleFailed(Player player) {
        battleFailedPanel.show(player);
    }

    public void setOnWeaponChosen(Consumer<Weapon> action) {
        battleFailedPanel.setOnWeaponChosen(action);
    }

    public void setOnTryAgain(Runnable action) {
        battleFailedPanel.setOnTryAgain(action);
    }

    public void showMessage(String text) {
        battlePanel.showMessage(text);
    }

    // Asks before an edit that would glitch the monster. Runs onProceed only if the player goes ahead
    public void askToGlitch(Runnable onProceed) {
        glitchWarningPanel.ask(onProceed);
    }

    // A broken edit went through: error windows pile up over the battle
    public void showErrors() {
        errorSpam.spam();
    }

    public void setOnAttack(Runnable action) {
        playerControlPanel.setOnAttack(action);
    }

    public void setOnVariantTyped(Consumer<String> action) {
        playerControlPanel.setOnVariantTyped(action);
    }

    public void setOnAbilityTyped(BiConsumer<Integer, String> action) {
        playerControlPanel.setOnAbilityTyped(action);
    }

    public void setOnAbilityTrashed(Consumer<Integer> action) {
        playerControlPanel.setOnAbilityTrashed(action);
    }

    public void setOnSkip(Runnable action) {
        battlePanel.setOnSkip(action);
    }

    public void setOnMonsterNameClicked(Runnable action) {
        battlePanel.setOnMonsterNameClicked(action);
    }

    public void setMonsterNameClickable(boolean clickable) {
        battlePanel.setMonsterNameClickable(clickable);
    }
}
