package graphics.panels.exploration;

import entities.Player;
import graphics.assets.CodeBlock;
import graphics.assets.HealthBar;
import graphics.assets.Shine;
import graphics.assets.Sprites;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;

/*
Summary:
The player's HP and Code Blocks while exploring, and the backpack that opens the inventory.
 */
public class PlayerInfoPanel extends HBox {
    private static final int BACKPACK_HEIGHT = 60; // twice its size in pixels, so it stays sharp
    private static final double GLOW_MIN = 6;  // the glow's radius at its smallest
    private static final double GLOW_MAX = 18; // and at its biggest
    private static final int CODE_BLOCK_HEIGHT = 64; // its own size in pixels, so it stays sharp
    private static final int HEALTH_BAR_SCALE = 2; // smaller than in battle, so it doesn't crowd the scene

    // Only a picture, with no wooden frame. It lights up a little while the mouse is over it
    private static final Background CLEAR = Background.fill(Color.TRANSPARENT);
    private static final Background HOVERED = Background.fill(Color.rgb(255, 255, 255, 0.15));

    private final HealthBar health = new HealthBar(HEALTH_BAR_SCALE);
    private final Label codeBlocks = new Label();
    private final Button inventoryButton = new Button("(I)");
    private final ImageView backpack = new ImageView(Sprites.loadUnscaled("ui/backpack"));
    private final Shine shine = new Shine(backpack, GLOW_MIN, GLOW_MAX);

    public PlayerInfoPanel() {
        super(20);
        setAlignment(Pos.CENTER_LEFT);
        backpack.setSmooth(false);
        backpack.setPreserveRatio(true);
        backpack.setFitHeight(BACKPACK_HEIGHT);
        inventoryButton.setGraphic(backpack);
        inventoryButton.setTextFill(Color.WHITE);
        inventoryButton.setPadding(new Insets(2));
        inventoryButton.backgroundProperty().bind(
                Bindings.when(inventoryButton.hoverProperty()).then(HOVERED).otherwise(CLEAR));
        ImageView codeBlock = new ImageView(Sprites.loadUnscaled(CodeBlock.PICTURE));
        codeBlock.setSmooth(false);
        codeBlock.setPreserveRatio(true);
        codeBlock.setFitHeight(CODE_BLOCK_HEIGHT);
        codeBlocks.setGraphic(codeBlock); // the picture, then how many
        inventoryButton.setFocusTraversable(false); // the keyboard is for walking and dialogue
        getChildren().addAll(health, codeBlocks, inventoryButton);
    }

    public void showPlayer(Player player) {
        health.show(player);
        codeBlocks.setText("x" + player.getCodeBlocks());
    }

    // A new weapon: the backpack glows until the inventory is opened
    public void shineBackpack() {
        shine.start();
    }

    public void stopShining() {
        shine.stop();
    }

    public void setOnInventory(Runnable action) {
        inventoryButton.setOnAction(e -> action.run());
    }

    public void setInventoryEnabled(boolean enabled) {
        inventoryButton.setDisable(!enabled);
    }

    // False if the inventory is turned off, or the player doesn't have one yet
    public boolean canOpenInventory() {
        return isVisible() && !inventoryButton.isDisabled();
    }
}
