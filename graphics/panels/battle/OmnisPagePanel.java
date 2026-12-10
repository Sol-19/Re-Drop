package graphics.panels.battle;

import graphics.assets.Sprites;
import graphics.panels.OverlayPanel;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import sounds.Sounds;

/*
Summary:
The open Omnis book. Its first page explains the abilities. After it, there's a page for every monster
the player has met, in the order of ENTRIES. It opens on the one being fought. The arrows or the arrow keys turn the pages.
 */
public class OmnisPagePanel extends OverlayPanel {
    private static final double PAGE_HEIGHT = 0.8;   // part of the screen's height
    private static final double PAGE_RATIO = 1.5;    // the book art is 1.5 times as wide as it is tall
    private static final double ARROW_HEIGHT = 0.12; // part of the page's height
    private static final double ARROW_RATIO = 10.0 / 17; // the arrow's sprite is 10 pixels wide and 17 tall
    private static final double ARROW_GAP = 24;      // from the page's side to the arrow
    private static final String ABILITIES = "Abilities"; // always there, even before the first monster
    private static final List<String> ENTRIES = List.of(ABILITIES, "Slime", "Wolf", "Ghoul", "Golem", "Chimera");

    private final List<String> pages = new ArrayList<>(List.of(ABILITIES));
    private final ImageView page = new ImageView();
    private final ImageView previousArrow = createArrow(-1);
    private final ImageView nextArrow = createArrow(1);
    private String fighting;
    private int shown;

    public OmnisPagePanel() {
        box.setStyle("-fx-background-color: transparent;"); // the art has its own border
        box.setPadding(Insets.EMPTY);
        box.prefHeightProperty().bind(heightProperty().multiply(PAGE_HEIGHT));
        box.prefWidthProperty().bind(box.prefHeightProperty().multiply(PAGE_RATIO));
        page.setPreserveRatio(true);
        page.fitWidthProperty().bind(box.prefWidthProperty());
        setContent(page);

        previousArrow.setOnMouseClicked(e -> turn(-1));
        nextArrow.setOnMouseClicked(e -> turn(1));
        getChildren().addAll(previousArrow, nextArrow);
        addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.LEFT) {
                turn(-1);
                e.consume();
            } else if (e.getCode() == KeyCode.RIGHT) {
                turn(1);
                e.consume();
            }
        });
    }

    // Adds the monster's page the first time it's met. It's the page the book opens on.
    // Returns true only when the page is new
    public boolean meet(String enemyName) {
        if (!ENTRIES.contains(enemyName)) {
            return false;
        }
        fighting = enemyName;
        if (pages.contains(enemyName)) {
            return false;
        }
        pages.add(enemyName);
        pages.sort(Comparator.comparingInt(ENTRIES::indexOf));
        return true;
    }

    @Override
    public void open() {
        shown = Math.max(pages.indexOf(fighting), 0);
        showPage();
        super.open();
    }

    // A direction of -1 points left and 1 points right
    private ImageView createArrow(int direction) {
        ImageView arrow = new ImageView(Sprites.loadUnscaled("omnis/arrow"));
        arrow.setSmooth(false);
        arrow.setPreserveRatio(true);
        arrow.setScaleX(direction);
        arrow.setCursor(Cursor.HAND);
        arrow.fitHeightProperty().bind(box.prefHeightProperty().multiply(ARROW_HEIGHT));
        arrow.translateXProperty().bind(box.prefWidthProperty()
                .add(arrow.fitHeightProperty().multiply(ARROW_RATIO)).divide(2).add(ARROW_GAP).multiply(direction));
        return arrow;
    }

    private void turn(int direction) {
        int next = shown + direction;
        if (next >= 0 && next < pages.size()) {
            shown = next;
            Sounds.play("page");
            showPage();
        }
    }

    private void showPage() {
        page.setImage(Sprites.loadUnscaled("omnis/entries/" + pages.get(shown).toLowerCase()));
        previousArrow.setVisible(shown > 0);
        nextArrow.setVisible(shown < pages.size() - 1);
    }
}
