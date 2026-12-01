package graphics.panels;

import javafx.scene.control.Label;
import javafx.scene.layout.Pane;

public class DecisionsPanel extends Pane{
    public DecisionsPanel(){
        setStyle("-fx-border-color: #404040; -fx-border-width: 3;");
        Label panelLabel = new Label("THIS IS THE DECISIONS PANEL");
        getChildren().add(panelLabel);
    }
}
