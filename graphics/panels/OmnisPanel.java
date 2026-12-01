package graphics.panels;

import javafx.scene.control.Label;
import javafx.scene.layout.Pane;

public class OmnisPanel extends Pane{
    public OmnisPanel(){
        setStyle("-fx-border-color: #404040; -fx-border-width: 3;");
        Label panelLabel = new Label("THIS IS THE OMNIS PANEL");
        getChildren().add(panelLabel);
    }
}
