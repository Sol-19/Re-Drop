package graphics.panels;

import javafx.scene.control.Label;
import javafx.scene.layout.Pane;

public class TerminalPanel extends Pane{
    public TerminalPanel(){
        setStyle("-fx-border-color: #404040; -fx-border-width: 3;");
        Label panelLabel = new Label("THIS IS THE TERMINAL PANEL");
        getChildren().add(panelLabel);
    }
}
