package graphics.panels;

import entities.Player;
import graphics.assets.PlayerSprite;
import items.weapons.Weapon;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import story.Act0;
import story.StoryScene;

/*
Summary:
The side-view level. Everything except the MC is a placeholder until the sprites are ready.
 */
public class ExplorationPanel extends StackPane {
    private static final double GROUND_HEIGHT = 0.18; // part of the screen's height
    private static final double PLAYER_WIDTH = 0.035; // part of the screen's width

    private static final double PLAYER_SIZE = 0.2;    // the sprite's height, as part of the screen's height
    private static final double FEET = 60.0 / 64;     // the sprite is 64 pixels tall and the feet end at pixel 60

    private final Pane world = new Pane();
    private final PlayerSprite player = new PlayerSprite();
    private Label omnis;
    private final Label hpLabel = new Label();
    private final ProgressBar hpBar = new ProgressBar();
    private final Label codeBlocksLabel = new Label();
    private final HBox codeBlocks = new HBox(5);
    private final Button inventoryButton = new Button("Inventory (I)");
    private final HBox playerBox = new HBox(20);
    private final InventoryPanel inventory = new InventoryPanel();
    private final Label area = new Label();
    private final Label background = new Label();

    private StoryScene scene;
    private double playerX; // the MC's left side, as part of the screen's width
    private String aheadSprite = "";
    private double aheadX;

    public ExplorationPanel() {
        getChildren().add(world);
        inventoryButton.setFocusTraversable(false); // the keyboard is for walking and dialogue
        inventoryButton.setOnAction(e -> toggleInventory());
        playerBox.getChildren().addAll(new VBox(5, hpLabel, hpBar),
                new VBox(5, codeBlocksLabel, codeBlocks), inventoryButton);
        playerBox.setAlignment(Pos.CENTER_LEFT);
        addBorderedBox(playerBox, Pos.TOP_LEFT, 12);
        addBorderedBox(area, Pos.TOP_RIGHT, 12);
        addBorderedBox(background, Pos.TOP_CENTER, 50);

        inventory.setVisible(false);
        getChildren().add(inventory); // added last so it's in front of everything

        // Redraw when the window changes size
        widthProperty().addListener(e -> drawWorld());
        heightProperty().addListener(e -> drawWorld());
    }

    public void setOnWeaponChosen(Consumer<Weapon> action) {
        inventory.setOnWeaponChosen(action);
    }

    // Opens the inventory, or closes it if it's open. Does nothing if it's turned off or the MC doesn't have one yet
    public void toggleInventory() {
        if (playerBox.isVisible() && !inventoryButton.isDisabled()) {
            inventory.setVisible(!inventory.isVisible());
        }
    }

    // Turning it off also closes it
    public void setInventoryEnabled(boolean enabled) {
        inventoryButton.setDisable(!enabled);
        if (!enabled) {
            inventory.setVisible(false);
        }
    }

    public boolean isInventoryOpen() {
        return inventory.isVisible();
    }

    // Shows the player's HP, Code Blocks and weapons
    public void showPlayer(Player player) {
        hpLabel.setText("HP: " + player.getHealthPoints() + " / " + player.getMaxHealthPoints());
        hpBar.setProgress((double) player.getHealthPoints() / player.getMaxHealthPoints());

        codeBlocksLabel.setText("Code Blocks: " + player.getCodeBlocks());
        codeBlocks.getChildren().clear();
        for (int i = 0; i < player.getCodeBlocks(); i++) {
            codeBlocks.getChildren().add(new CodeBlock());
        }

        inventory.showWeapons(player);
    }

    public void showScene(StoryScene newScene) {
        scene = newScene;
        playerX = scene.startX();
        player.stand();
        player.faceRight();
        playerBox.setVisible(scene != Act0.CAS); // she's a normal student until she wakes up in the dungeon
        area.setText(scene.name());
        background.setText(scene.background());
        drawWorld();
    }

    // A negative distance runs left. Stops at the edges of the screen
    public void movePlayer(double distance) {
        playerX = Math.clamp(playerX + distance, 0, 1 - PLAYER_WIDTH);
        if (distance < 0) {
            player.faceLeft();
        } else {
            player.faceRight();
        }
        player.run(playerX);
        placePlayer();
    }

    public void stopPlayer() {
        player.stand();
    }

    public void getUp(Runnable onFinished) {
        setInventoryEnabled(false);
        player.getUp(() -> {
            setInventoryEnabled(true);
            onFinished.run();
        });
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

    private void addBorderedBox(Region box, Pos position, double top) {
        box.setStyle("-fx-border-color: #808080; -fx-padding: 4 10; -fx-font-size: 14;");
        box.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE); // only as big as what's inside
        StackPane.setAlignment(box, position);
        StackPane.setMargin(box, new Insets(top, 12, 0, 12));
        getChildren().add(box);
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

        // Added last so they're in front of everything
        omnis = addBox("OMNIS", 0, 0, 0.035, 0.05);
        omnis.setVisible(scene.hasOmnis());
        player.setFitHeight(PLAYER_SIZE * getHeight());
        world.getChildren().add(player);
        placePlayer();
    }

    // Moves the MC, and Omnis with them, without redrawing the rest of the world
    private void placePlayer() {
        double size = player.getFitHeight();
        double center = (playerX + PLAYER_WIDTH / 2) * getWidth();
        player.relocate(center - size / 2, (1 - GROUND_HEIGHT) * getHeight() - size * FEET);
        omnis.relocate((playerX + 0.055) * getWidth(), 0.62 * getHeight());
    }

    // A box standing on the ground
    private void addSprite(String name, double x, double width, double height) {
        addBox(name, x, 1 - GROUND_HEIGHT - height, width, height);
    }

    // Positions and sizes are parts of the screen, so 0.5 is half of it
    private Label addBox(String name, double x, double y, double width, double height) {
        Label box = new Label(name);
        box.setStyle("-fx-background-color: #e4e4e4; -fx-border-color: #404040; -fx-font-size: 11;");
        box.setAlignment(Pos.CENTER);
        box.setPrefSize(width * getWidth(), height * getHeight());
        box.relocate(x * getWidth(), y * getHeight());
        world.getChildren().add(box);
        return box;
    }
}
