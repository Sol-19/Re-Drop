package graphics.screens;

import graphics.panels.BattlePanel;
import graphics.panels.DecisionsPanel;
import graphics.panels.OmnisPanel;
import graphics.panels.TerminalPanel;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/*
Summary:
The battle screen. The arena takes the top half, and the bottom row
holds Decisions, Terminal and Omnis side by side.
 */
public class BattleScreen extends VBox {
    private final BattlePanel battlePanel = new BattlePanel();
    private final DecisionsPanel decisionsPanel = new DecisionsPanel();
    private final TerminalPanel terminalPanel = new TerminalPanel();
    private final OmnisPanel omnisPanel = new OmnisPanel();

    public BattleScreen() {
        battlePanel.prefHeightProperty().bind(heightProperty().divide(2));

        HBox bottomRow = new HBox(10, decisionsPanel, terminalPanel, omnisPanel);

        decisionsPanel.prefWidthProperty().bind(bottomRow.widthProperty().multiply(0.25));
        omnisPanel.prefWidthProperty().bind(bottomRow.widthProperty().multiply(0.25));
        HBox.setHgrow(terminalPanel, Priority.ALWAYS);

        VBox.setVgrow(bottomRow, Priority.ALWAYS);

        getChildren().addAll(battlePanel, bottomRow);
    }
}
