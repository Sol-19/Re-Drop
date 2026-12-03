package graphics.panels;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;

/*
Summary:
The side-view level. Everything here is a placeholder until the sprites are ready.
 */
public class ExplorationPanel extends StackPane {
    private static final double GROUND_HEIGHT = 0.18; // part of the screen's height

    private final Pane world = new Pane();

    public ExplorationPanel() {
        getChildren().add(world);
        addLabel("HP    Code Blocks    Weapons", Pos.TOP_LEFT, 12);
        addLabel("AREA NAME", Pos.TOP_RIGHT, 12);
        addLabel("BACKGROUND", Pos.TOP_CENTER, 50);
        addLabel("Z: open", Pos.TOP_CENTER, 90);

        // Redraw when the window changes size
        widthProperty().addListener(e -> drawWorld());
        heightProperty().addListener(e -> drawWorld());
    }

    private void addLabel(String text, Pos position, double top) {
        Label label = new Label(text);
        label.setStyle("-fx-border-color: #808080; -fx-padding: 4 10; -fx-font-size: 14;");
        StackPane.setAlignment(label, position);
        StackPane.setMargin(label, new Insets(top, 12, 0, 12));
        getChildren().add(label);
    }

    private void drawWorld() {
        world.getChildren().clear();
        addBox("GROUND", 0, 1 - GROUND_HEIGHT, 1, GROUND_HEIGHT);
        addSprite("ELOWEN", 0.18, 0.035, 0.13);
        addSprite("MC", 0.27, 0.035, 0.14);
        addBox("OMNIS", 0.325, 0.62, 0.035, 0.05); // floats beside the MC
        addSprite("CHEST", 0.45, 0.045, 0.055);
        addSprite("MONSTER", 0.62, 0.11, 0.13);
        addSprite("EXIT", 0.92, 0.045, 0.25);
    }

    // A box standing on the ground
    private void addSprite(String name, double x, double width, double height) {
        addBox(name, x, 1 - GROUND_HEIGHT - height, width, height);
    }

    // Positions and sizes are parts of the screen, so 0.5 is half of it
    private void addBox(String name, double x, double y, double width, double height) {
        Label box = new Label(name);
        box.setStyle("-fx-background-color: #e4e4e4; -fx-border-color: #404040; -fx-font-size: 11;");
        box.setAlignment(Pos.CENTER);
        box.setPrefSize(width * getWidth(), height * getHeight());
        box.relocate(x * getWidth(), y * getHeight());
        world.getChildren().add(box);
    }
}
