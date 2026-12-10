package graphics.panels;

import graphics.assets.Wood;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

/*
Summary:
A box in the middle of the screen, on top of everything. It covers the whole screen,
so nothing else can be clicked. X, Esc or clicking outside the box closes it.
 */
public class OverlayPanel extends StackPane {
    protected final StackPane box = new StackPane();

    public OverlayPanel() {
        Button closeButton = new Button("X");
        Wood.styleButton(closeButton);
        closeButton.setOnAction(e -> setVisible(false));
        StackPane.setAlignment(closeButton, Pos.TOP_RIGHT);

        box.setStyle("-fx-background-color: white; -fx-border-color: #404040; -fx-border-width: 3; -fx-font-size: 22;");
        box.setPadding(new Insets(12));
        box.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE); // doesn't stretch to the whole screen
        box.getChildren().add(closeButton);
        getChildren().add(box);

        setVisible(false);
        setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                setVisible(false);
            }
        });
        setOnMouseClicked(e -> {
            if (e.getTarget() == this) { // outside the box
                setVisible(false);
            }
        });
    }

    public void open() {
        setVisible(true);
        requestFocus(); // so it hears Esc
    }

    protected void setContent(Node content) {
        box.getChildren().add(0, content); // behind the X
    }
}
