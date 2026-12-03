package graphics.screens;

import graphics.panels.BattlePanel;
import graphics.panels.PlayerControlPanel;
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

    public void setOnSkip(Runnable action) {
        battlePanel.setOnSkip(action);
    }
}
