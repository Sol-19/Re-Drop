package graphics.panels.battle;

import graphics.assets.CodeBlock;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

/*
Summary:
The player's choices in battle: attack with a weapon, or use a Code Block to edit the monster.
 */
public class DecisionsPanel extends VBox {
    private static final int ATTACK_FONT_SIZE = 28;

    private final Button attackButton = new Button("ATTACK");
    private final Label codeBlocksLabel = new Label();
    private final FlowPane codeBlocks = new FlowPane(5, 5);
    private final FlowPane weapons = new FlowPane(5, 5);
    private final Label trash = new Label("Trash: drop an ability here");

    public DecisionsPanel() {
        setStyle("-fx-border-color: #404040; -fx-border-width: 3; -fx-font-size: 20;");
        setSpacing(6);
        setPadding(new Insets(10));

        attackButton.setFont(Font.font(ATTACK_FONT_SIZE));
        attackButton.setMaxWidth(Double.MAX_VALUE); // lets it stretch to the panel's width
        attackButton.setFocusTraversable(false); // so Space can't attack by accident

        trash.setStyle("-fx-border-color: #808080; -fx-border-style: dashed; -fx-padding: 4;");
        trash.setAlignment(Pos.CENTER);
        trash.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        VBox.setVgrow(trash, Priority.ALWAYS); // fills the rest of the panel, so it's easy to drop on

        getChildren().addAll(attackButton, codeBlocksLabel, codeBlocks,
                new Label("Attack with"), weapons, trash);
    }

    public void setOnAttack(Runnable action) {
        attackButton.setOnAction(e -> action.run());
    }

    // The action gets the slot of the ability dropped in the trash
    public void setOnAbilityTrashed(Consumer<Integer> action) {
        trash.setOnDragOver(e -> {
            if (e.getGestureSource() instanceof Text) { // an ability, not a Code Block
                e.acceptTransferModes(TransferMode.MOVE);
            }
        });
        trash.setOnDragDropped(e -> {
            e.setDropCompleted(true);
            action.accept(Integer.valueOf(e.getDragboard().getString()));
        });
    }

    public void showCodeBlocks(int count) {
        codeBlocksLabel.setText("Code Blocks: " + count);
        codeBlocks.getChildren().clear();
        for (int i = 0; i < count; i++) {
            CodeBlock block = new CodeBlock();
            block.setOnDragDetected(e -> dragCodeBlock(block));
            codeBlocks.getChildren().add(block);
        }
    }

    private void dragCodeBlock(CodeBlock block) {
        Dragboard drag = block.startDragAndDrop(TransferMode.MOVE);
        drag.setDragView(block.snapshot(null, null)); // the picture that follows the mouse
        ClipboardContent content = new ClipboardContent();
        content.putString(block.getText()); // JavaFX cancels the drag if it carries nothing
        drag.setContent(content);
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
