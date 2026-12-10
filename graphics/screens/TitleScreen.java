package graphics.screens;

import graphics.assets.Fonts;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/*
Summary:
The title screen. Placeholder text until the real title art is ready.
 */
public class TitleScreen extends VBox {
    public TitleScreen() {
        setStyle(Fonts.TEXT_STYLE);
        setAlignment(Pos.CENTER);
        setSpacing(24);

        Label title = new Label("Re:Drop");
        title.setStyle("-fx-font-family: '" + Fonts.TITLE + "'; -fx-font-size: 120;");
        getChildren().addAll(title, new Label("Press Enter to start"));
    }
}
