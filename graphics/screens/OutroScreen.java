package graphics.screens;

import graphics.assets.Fonts;
import javafx.geometry.Pos;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

/*
Summary:
The last screen, after "To be continued...". The same movie as the title screen,
with the team's logo and "Presented by Drop54" on top.
The logo is a placeholder box for now: swap logoPlaceholder() for an ImageView once the picture exists.
 */
public class OutroScreen extends MovieScreen {
    private static final double LOGO_SIZE = 200;
    private static final double LOGO_BORDER = 4;
    private static final double LOGO_TEXT_SIZE = 32;
    private static final double LOGO_TEXT_OUTLINE = 2;
    private static final double CREDIT_SIZE = 72;
    private static final double CREDIT_OUTLINE = 4;
    private static final double TEXT_SPACING = 40;

    public OutroScreen() {
        Text credit = outlinedText("Presented by Drop54", Fonts.TITLE, CREDIT_SIZE, CREDIT_OUTLINE);
        VBox texts = new VBox(TEXT_SPACING, logoPlaceholder(), credit);
        texts.setAlignment(Pos.CENTER);
        getChildren().add(texts);
    }

    // A dashed cream square that says LOGO, where the team's logo will go
    private static StackPane logoPlaceholder() {
        StackPane logo = new StackPane(outlinedText("LOGO", Fonts.TEXT, LOGO_TEXT_SIZE, LOGO_TEXT_OUTLINE));
        logo.setMinSize(LOGO_SIZE, LOGO_SIZE);
        logo.setMaxSize(LOGO_SIZE, LOGO_SIZE);
        logo.setStyle("-fx-border-color: " + CREAM + ";"
                + "-fx-border-width: " + LOGO_BORDER + ";"
                + "-fx-border-style: dashed;"
                + "-fx-background-color: rgba(0,0,0,0.4);");
        return logo;
    }
}
