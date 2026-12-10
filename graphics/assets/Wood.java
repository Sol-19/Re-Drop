package graphics.assets;

import javafx.beans.Observable;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderImage;
import javafx.scene.layout.BorderRepeat;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Paint;
import javafx.scene.paint.Stop;

/*
Summary:
The wooden look shared by the whole game.
A panel gets it with setStyle(Wood.PANEL_STYLE) or Wood.WHITE_PANEL_STYLE, a button with Wood.styleButton(button).
 */
public class Wood {
    private static final String DARK_TEXT = "#3b2014"; // readable on light wood

    // For setStyle(). The last color is the one every label inside the panel uses
    public static final String PANEL_STYLE = panelStyle("dark-wood", "white");
    public static final String WHITE_PANEL_STYLE = panelStyle("white-wood", DARK_TEXT);

    // The picture is only the frame: its corners never stretch. The middle is the button's background
    private static final BorderWidths FRAME_EDGES = new BorderWidths(40, 44, 52, 40); // in button.png
    private static final BorderWidths FRAME_EDGES_SHOWN = new BorderWidths(20, 22, 26, 20); // on the screen, at half their size
    private static final Border FRAME = new Border(new BorderImage(Sprites.loadUnscaled("ui/button"),
            FRAME_EDGES_SHOWN, Insets.EMPTY, FRAME_EDGES, false, BorderRepeat.STRETCH, BorderRepeat.STRETCH));
    private static final Insets MIDDLE = new Insets(19, 21, 25, 19); // 1 pixel under the frame, so there's no gap
    private static final Insets TEXT_PADDING = new Insets(-4, 6, -4, 6); // the frame already leaves space around the text
    private static final Color TEXT_COLOR = Color.web(DARK_TEXT);

    private static final Background NORMAL = middle(twoTones("#e4c664", "#d2a24e"));
    private static final Background HOVERED = middle(twoTones("#f3dc8c", "#e4b660"));
    private static final Background PRESSED = middle(Color.web("#c08f40"));
    private static final Background SELECTED = middle(Color.web("#fff3c4")); // the equipped weapon

    private Wood() {
        // only has constants and static methods, never created
    }

    // The picture is one in the ui folder
    private static String panelStyle(String picture, String textColor) {
        return "-fx-background-image: url('file:graphics/assets/ui/" + picture + ".png');"
                + "-fx-background-repeat: repeat; -fx-border-color: #1c0f09; -fx-border-width: 3;"
                + "-fx-text-background-color: " + textColor + ";";
    }

    // Gives the button its frame, and a middle that changes while it's hovered, pressed or selected
    public static void styleButton(ButtonBase button) {
        button.setBorder(FRAME);
        button.setPadding(TEXT_PADDING);
        button.setTextFill(TEXT_COLOR);
        // JavaFX runs chooseBackground again whenever one of these changes
        Observable[] changes = button instanceof ToggleButton toggle
                ? new Observable[] {button.hoverProperty(), button.armedProperty(), toggle.selectedProperty()}
                : new Observable[] {button.hoverProperty(), button.armedProperty()};
        button.backgroundProperty().bind(Bindings.createObjectBinding(() -> chooseBackground(button), changes));
    }

    // The middle keeps this color from now on, even while the button is hovered
    public static void colorButton(ButtonBase button, Color color) {
        button.backgroundProperty().unbind();
        button.setBackground(middle(color));
    }

    private static Background chooseBackground(ButtonBase button) {
        if (button instanceof ToggleButton toggle && toggle.isSelected()) {
            return SELECTED;
        }
        if (button.isArmed()) {
            return PRESSED;
        }
        return button.isHover() ? HOVERED : NORMAL;
    }

    private static Background middle(Paint color) {
        return new Background(new BackgroundFill(color, CornerRadii.EMPTY, MIDDLE));
    }

    // The top half in one color and the bottom half in the other, with a sharp line between them
    private static LinearGradient twoTones(String top, String bottom) {
        return new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0.5, Color.web(top)), new Stop(0.5, Color.web(bottom)));
    }
}
