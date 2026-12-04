package graphics.panels.battle;

import entities.Monster;
import entities.Player;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

/*
Summary:
The bottom row of the battle: Decisions, Terminal and Omnis, side by side.
 */
public class PlayerControlPanel extends HBox {
    private final DecisionsPanel decisionsPanel = new DecisionsPanel();
    private final TerminalPanel terminalPanel = new TerminalPanel();
    private final OmnisPanel omnisPanel = new OmnisPanel();

    public PlayerControlPanel() {
        decisionsPanel.prefWidthProperty().bind(widthProperty().multiply(0.25));
        omnisPanel.prefWidthProperty().bind(widthProperty().multiply(0.25));
        setHgrow(terminalPanel, Priority.ALWAYS);
        setSpacing(10);
        getChildren().addAll(decisionsPanel, terminalPanel, omnisPanel);
    }

    public void showFighters(Player player, Monster monster) {
        decisionsPanel.showCodeBlocks(player.getCodeBlocks());
        decisionsPanel.showWeapons(player.getEquippedWeapon().toString());
        terminalPanel.showMonster(monster);
    }

    public void setOnAttack(Runnable action) {
        decisionsPanel.setOnAttack(action);
    }

    public void setOnOpenOmnis(Runnable action) {
        omnisPanel.setOnOpen(action);
    }

    public void setOnVariantTyped(Consumer<String> action) {
        terminalPanel.setOnVariantTyped(action);
    }

    public void setOnAbilityTyped(BiConsumer<Integer, String> action) {
        terminalPanel.setOnAbilityTyped(action);
    }

    public void setOnAbilityTrashed(Consumer<Integer> action) {
        decisionsPanel.setOnAbilityTrashed(action);
    }
}
