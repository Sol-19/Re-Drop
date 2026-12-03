package graphics.panels;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

/*
Summary:
The player's choices in battle: attack with a weapon, or use a Code Block to edit the monster.
 */
public class DecisionsPanel extends VBox {
    private static final int ATTACK_FONT_SIZE = 18;
    private static final int CODE_BLOCK_SIZE = 30;

    private final Button attackButton = new Button("ATTACK");
    private final Label codeBlocksLabel = new Label();
    private final FlowPane codeBlocks = new FlowPane(5, 5);
    private final FlowPane weapons = new FlowPane(5, 5);
    private final Label trash = new Label("Trash: drop an ability here");

    public DecisionsPanel() {
        setStyle("-fx-border-color: #404040; -fx-border-width: 3;");
        setSpacing(6);
        setPadding(new Insets(10));

        attackButton.setFont(Font.font(ATTACK_FONT_SIZE));
        attackButton.setMaxWidth(Double.MAX_VALUE); // lets it stretch to the panel's width

        trash.setStyle("-fx-border-color: #808080; -fx-border-style: dashed; -fx-padding: 4;");
        trash.setAlignment(Pos.CENTER);
        trash.setMaxWidth(Double.MAX_VALUE);

        getChildren().addAll(attackButton, codeBlocksLabel, codeBlocks,
                new Label("Attack with"), weapons, trash);

        // Temporary: sample items until the player has real Code Blocks and weapons
        showCodeBlocks(3);
        showWeapons("Dagger", "Earth Hammer");
    }

    public void showCodeBlocks(int count) {
        codeBlocksLabel.setText("Code Blocks: " + count);
        codeBlocks.getChildren().clear();
        for (int i = 0; i < count; i++) {
            Label block = new Label("{ }");
            block.setStyle("-fx-border-color: #404040;");
            block.setAlignment(Pos.CENTER);
            block.setMinSize(CODE_BLOCK_SIZE, CODE_BLOCK_SIZE);
            codeBlocks.getChildren().add(block);
        }
    }

    // Shows one button per weapon. The first weapon starts selected
    public void showWeapons(String... names) {
        ToggleGroup group = new ToggleGroup(); // only one weapon can be selected at a time
        weapons.getChildren().clear();
        for (String name : names) {
            RadioButton weapon = new RadioButton(name);
            weapon.getStyleClass().setAll("toggle-button"); // looks like a button, not a radio circle
            weapon.setToggleGroup(group);
            weapons.getChildren().add(weapon);
        }
        if (names.length > 0) {
            group.selectToggle(group.getToggles().get(0));
        }
    }
}
