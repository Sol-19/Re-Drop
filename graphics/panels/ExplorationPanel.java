package graphics.panels;

import javafx.scene.control.Label;
import javafx.scene.layout.Pane;

public class ExplorationPanel extends Pane{

    public ExplorationPanel(){
        setStyle("-fx-border-color: #404040; -fx-border-width: 3;");
        Label panelLabel = new Label("THIS IS THE EXPLORATION PANEL");
        getChildren().add(panelLabel);
    }
}
