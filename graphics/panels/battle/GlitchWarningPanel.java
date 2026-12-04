package graphics.panels.battle;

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
    private final Label reason = new Label();
    private final Button castButton = new Button("Cast it anyway");
    private final Button cancelButton = new Button("Don't cast it");

    public GlitchWarningPanel() {
        cancelButton.setOnAction(e -> setVisible(false));
        HBox buttons = new HBox(12, castButton, cancelButton);
        buttons.setAlignment(Pos.CENTER);

        VBox text = new VBox(12, new Label("Omnis trembles..."), reason,
                new Label("\"Stop, kid! This spell will corrupt the monster!\""), buttons);
        text.setAlignment(Pos.CENTER);
        text.setPadding(new Insets(10, 60, 10, 60)); // keeps the text away from the X
        setContent(text);
    }

    // Runs onProceed only if the player goes ahead
    public void ask(String text, Runnable onProceed) {
        reason.setText(text);
        castButton.setOnAction(e -> {
            setVisible(false);
            onProceed.run();
        });
        open();
    }
}
