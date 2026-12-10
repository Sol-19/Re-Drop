package graphics.panels.battle;

import graphics.assets.Fonts;
import graphics.assets.Wood;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/*
Summary:
Covers the battle when the player loses, until they try again.
 */
public class BattleFailedPanel extends VBox {
    private final Button tryAgainButton = new Button("Try again");

    public BattleFailedPanel() {
        super(24);
        Label title = new Label("Battle Failed");
        title.setStyle("-fx-text-fill: white; -fx-font-family: '" + Fonts.TITLE + "'; -fx-font-size: 80;");
        Wood.styleButton(tryAgainButton);
        tryAgainButton.setStyle("-fx-font-size: 22;");

        getChildren().addAll(title, tryAgainButton);
        setAlignment(Pos.CENTER);
        setStyle("-fx-background-color: rgba(0, 0, 0, 0.75);"); // see-through, so the battle still shows behind it
        setVisible(false);
    }

    public void setOnTryAgain(Runnable action) {
        tryAgainButton.setOnAction(e -> {
            setVisible(false);
            action.run();
        });
    }
}
