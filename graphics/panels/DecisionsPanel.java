package graphics.panels;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;

/*
Summary:
The player's choices in battle: attack the monster or edit its code.
 */
public class DecisionsPanel extends VBox {
    private final Button attackButton = new Button("Attack");
    private final Button editButton = new Button("Edit");

    public DecisionsPanel() {
        setStyle("-fx-border-color: #404040; -fx-border-width: 3;");
        setAlignment(Pos.CENTER);
        setSpacing(10);
        getChildren().addAll(attackButton, editButton);
    }
}
