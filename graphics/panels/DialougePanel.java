package graphics.panels;

import javafx.scene.control.Label;
import javafx.scene.layout.Pane;

public class DialougePanel extends Pane{
    public DialougePanel(){
        setStyle("-fx-border-color: #404040; -fx-border-width: 3;");
        Label panelLabel = new Label("THIS IS THE DIALOGUE PANEL");
        getChildren().add(panelLabel);
    }
}
