package graphics.panels.battle;

import graphics.assets.Wood;
import graphics.panels.OverlayPanel;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/*
Summary:
Asks the player before an edit that would glitch the monster. Closing it cancels the edit.
 */
public class GlitchWarningPanel extends OverlayPanel {
    private final Button castButton = new Button("Cast anyway");
    private final Button cancelButton = new Button("Cancel");

    public GlitchWarningPanel() {
        box.setStyle(Wood.PANEL_STYLE + "-fx-font-size: 22;"); // wooden like the other panels
        Wood.styleButton(castButton);
        Wood.styleButton(cancelButton);
        cancelButton.setOnAction(e -> setVisible(false));
        HBox buttons = new HBox(12, castButton, cancelButton);
        buttons.setAlignment(Pos.CENTER);

        VBox text = new VBox(12, new Label("You're about to break the rules of this world."),
                new Label("Are you sure you want to make this edit?"), buttons);
        text.setAlignment(Pos.CENTER);
        text.setPadding(new Insets(10, 80, 10, 80)); // keeps the text away from the X
        setContent(text);
    }

    // Runs onProceed only if the player goes ahead
    public void ask(Runnable onProceed) {
        castButton.setOnAction(e -> {
            setVisible(false);
            onProceed.run();
        });
        open();
    }
}
