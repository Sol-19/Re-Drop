package graphics.panels;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import story.StoryScene;

/*
Summary:
The side-view level. Everything here is a placeholder until the sprites are ready.
 */
public class ExplorationPanel extends StackPane {
    private static final double GROUND_HEIGHT = 0.18; // part of the screen's height
    private static final double PLAYER_WIDTH = 0.035; // part of the screen's width

    private final Pane world = new Pane();
    private final Label area = new Label();
    private final Label background = new Label();

    private StoryScene scene;
    private double playerX; // the MC's left side, as part of the screen's width
    private String aheadSprite = "";
    private double aheadX;

    public ExplorationPanel() {
        getChildren().add(world);
        addLabel(new Label("HP    Code Blocks    Weapons"), Pos.TOP_LEFT, 12);
        addLabel(area, Pos.TOP_RIGHT, 12);
        addLabel(background, Pos.TOP_CENTER, 50);

        // Redraw when the window changes size
        widthProperty().addListener(e -> drawWorld());
        heightProperty().addListener(e -> drawWorld());
    }

    public void showScene(StoryScene newScene) {
        scene = newScene;
        playerX = scene.startX();
        area.setText(scene.name());
        background.setText(scene.background());
        drawWorld();
    }

    // A negative distance moves the MC left. Stops at the edges of the screen
    public void movePlayer(double distance) {
        playerX = Math.clamp(playerX + distance, 0, 1 - PLAYER_WIDTH);
        drawWorld();
    }

    public double getPlayerX() {
        return playerX;
    }

    // Shows a monster or chest a little past x, so the MC stops in front of it. "" shows nothing
    public void showAhead(String sprite, double x) {
        aheadSprite = sprite;
        aheadX = x + 0.1;
        drawWorld();
    }

    private void addLabel(Label label, Pos position, double top) {
        label.setStyle("-fx-border-color: #808080; -fx-padding: 4 10; -fx-font-size: 14;");
        StackPane.setAlignment(label, position);
        StackPane.setMargin(label, new Insets(top, 12, 0, 12));
        getChildren().add(label);
    }

    private void drawWorld() {
        world.getChildren().clear();
        addBox("GROUND", 0, 1 - GROUND_HEIGHT, 1, GROUND_HEIGHT);
        addSprite(scene.exit(), 0.92, 0.045, 0.25);
        switch (aheadSprite) {
            case "AIR SLIME" -> addBox(aheadSprite, aheadX, 0.58, 0.06, 0.08); // floats out of reach
            case "GREAT WOLF" -> addSprite(aheadSprite, aheadX, 0.11, 0.13);
            case "CHEST" -> addSprite(aheadSprite, aheadX, 0.045, 0.055);
            case "ENCYCLOPEDIA" -> addSprite(aheadSprite, aheadX, 0.07, 0.04);
            default -> { }
        }

        // Drawn last so they walk in front of everything. Omnis follows the MC
        if (scene.hasOmnis()) {
            addBox("OMNIS", playerX + 0.055, 0.62, 0.035, 0.05);
        }
        addSprite("MC", playerX, PLAYER_WIDTH, 0.14);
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
