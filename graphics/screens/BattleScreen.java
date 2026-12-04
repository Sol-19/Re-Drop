package graphics.screens;

import entities.Monster;
import entities.Player;
import graphics.panels.BattlePanel;
import graphics.panels.PlayerControlPanel;
import java.util.function.Consumer;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/*
Summary:
The battle screen. The arena takes the top half, and the bottom row
holds Decisions, Terminal and Omnis side by side.
 */
public class BattleScreen extends VBox {
    private final BattlePanel battlePanel = new BattlePanel();
    private final PlayerControlPanel playerControlPanel = new PlayerControlPanel();


    public BattleScreen() {
        battlePanel.prefHeightProperty().bind(heightProperty().divide(2));

        VBox.setVgrow(playerControlPanel, Priority.ALWAYS);

        getChildren().addAll(battlePanel, playerControlPanel);
    }

    public void showFighters(Player player, Monster monster) {
        battlePanel.showFighters(player, monster);
        playerControlPanel.showFighters(player, monster);
    }

    public void showMessage(String text) {
        playerControlPanel.showMessage(text);
    }

    public void setOnAttack(Runnable action) {
        playerControlPanel.setOnAttack(action);
    }

    public void setOnVariantTyped(Consumer<String> action) {
        playerControlPanel.setOnVariantTyped(action);
    }

    public void setOnSkip(Runnable action) {
        battlePanel.setOnSkip(action);
    }
}
