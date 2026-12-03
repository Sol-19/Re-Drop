package graphics.screens;

import graphics.panels.DialougePanel;
import graphics.panels.ExplorationPanel;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

/*
Summary:
The exploration screen. The world fills the screen and the dialogue box
sits on top of it at the bottom.
 */
public class ExplorationScreen extends StackPane {
    private final ExplorationPanel explorationPanel = new ExplorationPanel();
    private final DialougePanel dialougePanel = new DialougePanel();

    public ExplorationScreen() {
        dialougePanel.prefWidthProperty().bind(widthProperty().multiply(0.9));
        dialougePanel.prefHeightProperty().bind(heightProperty().multiply(0.3));
        dialougePanel.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        StackPane.setAlignment(dialougePanel, Pos.BOTTOM_CENTER);
        StackPane.setMargin(dialougePanel, new Insets(0, 0, 20, 0));

        dialougePanel.setVisible(false);

        getChildren().addAll(explorationPanel, dialougePanel);
    }

    public void movePlayer(double distance) {
        explorationPanel.movePlayer(distance);
    }

    // The box covers the characters, so it should only show while someone is talking
    public void toggleDialogue() {
        dialougePanel.setVisible(!dialougePanel.isVisible());
    }
}
