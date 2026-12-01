package graphics.panels;

import javafx.scene.layout.Pane;
import javafx.scene.control.Label;

public class BattlePanel extends Pane{
    public BattlePanel(){
        setStyle("-fx-border-color: #404040; -fx-border-width: 3;");
        Label panelLabel = new Label("THIS IS THE BATTLE PANEL");
        getChildren().add(panelLabel);
    }
}
