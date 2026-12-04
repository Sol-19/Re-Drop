package graphics.panels.exploration;

import entities.Player;
import graphics.assets.HealthBar;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

/*
Summary:
The player's HP and Code Blocks while exploring, and the button that opens the inventory.
 */
public class PlayerInfoPanel extends HBox {
    private final HealthBar health = new HealthBar();
    private final Label codeBlocks = new Label();
    private final Button inventoryButton = new Button("Inventory (I)");

    public PlayerInfoPanel() {
        super(20);
        setAlignment(Pos.CENTER_LEFT);
        inventoryButton.setFocusTraversable(false); // the keyboard is for walking and dialogue
        getChildren().addAll(health, codeBlocks, inventoryButton);
    }

    public void showPlayer(Player player) {
        health.show(player);
        codeBlocks.setText("Code Blocks: " + player.getCodeBlocks());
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
