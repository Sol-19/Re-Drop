package graphics.screens;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/*
Summary:
The title screen. Placeholder text until the real title art is ready.
 */
public class TitleScreen extends VBox {
    public TitleScreen() {
        setAlignment(Pos.CENTER);
        getChildren().addAll(new Label("RE:DROP"), new Label("Press Enter to start"));
    }
}
