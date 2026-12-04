package graphics.panels.battle;

import graphics.panels.OverlayPanel;
import javafx.scene.control.Label;

/*
Summary:
The open Omnis book. Placeholder until the page is ready.
 */
public class OmnisPagePanel extends OverlayPanel {
    private static final double PAGE_HEIGHT = 0.8; // part of the screen's height
    private static final double PAGE_RATIO = 1.5;  // the book art is 1.5 times as wide as it is tall

    public OmnisPagePanel() {
        setContent(new Label("THIS IS THE OMNIS PAGE"));
        box.prefHeightProperty().bind(heightProperty().multiply(PAGE_HEIGHT));
        box.prefWidthProperty().bind(box.prefHeightProperty().multiply(PAGE_RATIO));
    }
}
