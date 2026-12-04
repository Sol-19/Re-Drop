package graphics.panels;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/*
Summary:
Asks the player before an edit that would glitch the monster. It covers the whole screen,
so nothing else can be clicked. X, Esc or clicking outside the box cancels the edit.
 */
public class GlitchWarningPanel extends StackPane {
    private final Label reason = new Label();
    private final Button proceedButton = new Button("Proceed");

    public GlitchWarningPanel() {
        Button closeButton = new Button("X");
        closeButton.setOnAction(e -> setVisible(false));
        StackPane.setAlignment(closeButton, Pos.TOP_RIGHT);

        VBox text = new VBox(12, new Label("WARNING"), reason,
                new Label("This edit will glitch the monster!"), proceedButton);
        text.setAlignment(Pos.CENTER);
        text.setPadding(new Insets(10, 60, 10, 60)); // keeps the text away from the X

        StackPane box = new StackPane(text, closeButton);
        box.setStyle("-fx-background-color: white; -fx-border-color: #404040; -fx-border-width: 3; -fx-font-size: 18;");
        box.setPadding(new Insets(12));
        box.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE); // only as big as what's inside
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

    // Runs onProceed only if the player goes ahead
    public void ask(String text, Runnable onProceed) {
        reason.setText(text);
        proceedButton.setOnAction(e -> {
            setVisible(false);
            onProceed.run();
        });
        setVisible(true);
        requestFocus(); // so it hears Esc
    }
}
