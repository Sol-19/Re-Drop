package graphics.panels;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;
import javafx.stage.Window;

/*
Summary:
Asks the player before an edit that would glitch the monster.
X, Esc or clicking outside it cancels the edit.
 */
public class GlitchWarning extends Popup {
    private final Label reason = new Label();
    private final Button proceedButton = new Button("Proceed");

    public GlitchWarning() {
        Button closeButton = new Button("X");
        closeButton.setOnAction(e -> hide());
        // So the Enter that sent the name can't press them by accident
        closeButton.setFocusTraversable(false);
        proceedButton.setFocusTraversable(false);

        HBox top = new HBox(closeButton);
        top.setAlignment(Pos.TOP_RIGHT);
        VBox box = new VBox(12, top, reason, new Label("This edit will glitch the monster!"), proceedButton);
        box.setAlignment(Pos.CENTER);
        box.setStyle("-fx-background-color: white; -fx-border-color: firebrick; -fx-border-width: 3;"
                + "-fx-padding: 12 30 20 30; -fx-font-size: 18;");

        getContent().add(box);
        setAutoHide(true); // closes when the player clicks outside it
    }

    // Shows it in the middle of the window. Runs onProceed only if the player goes ahead
    public void ask(String text, Window window, Runnable onProceed) {
        reason.setText(text);
        proceedButton.setOnAction(e -> {
            hide();
            onProceed.run();
        });
        show(window);
        setX(window.getX() + (window.getWidth() - getWidth()) / 2);
        setY(window.getY() + (window.getHeight() - getHeight()) / 2);
    }
}
