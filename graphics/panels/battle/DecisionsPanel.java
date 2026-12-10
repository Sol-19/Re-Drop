package graphics.panels.battle;

import graphics.assets.CodeBlock;
import graphics.assets.Fonts;
import graphics.assets.Sprites;
import graphics.assets.Wood;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

/*
Summary:
The player's choices in battle: attack, or use a Code Block to edit the monster.
An ability dropped on the trash can is removed. The can opens while an ability is over it.
 */
public class DecisionsPanel extends VBox {
    private static final int ATTACK_FONT_SIZE = 28;
    private static final int MIN_TRASH_HEIGHT = 40; // for small windows with many Code Blocks
    private static final double CAN_HEIGHT = 0.85; // part of the trash area's height
    private static final Image CLOSED_CAN = Sprites.load("trash/closed");
    private static final Image OPEN_CAN = Sprites.load("trash/open");

    private final Button attackButton = new Button("ATTACK");
    private final Label codeBlocksLabel = new Label();
    private final FlowPane codeBlocks = new FlowPane(5, 5);
    private final ImageView can = new ImageView(CLOSED_CAN);
    private final StackPane trash = new StackPane(can);

    public DecisionsPanel() {
        setStyle("-fx-border-color: #404040; -fx-border-width: 3; -fx-font-size: 20;");
        setSpacing(6);
        setPadding(new Insets(10));

        Wood.styleButton(attackButton);
        attackButton.setFont(Font.font(Fonts.TEXT, ATTACK_FONT_SIZE));
        attackButton.setMaxWidth(Double.MAX_VALUE); // lets it stretch to the panel's width
        attackButton.setFocusTraversable(false); // so Space can't attack by accident

        trash.setStyle("-fx-border-color: #808080; -fx-border-style: dashed;");
        trash.setMinSize(0, MIN_TRASH_HEIGHT);
        trash.setPrefHeight(0); // the can fits the area, not the other way around
        VBox.setVgrow(trash, Priority.ALWAYS); // fills the rest of the panel, so it's easy to drop on
        can.setPreserveRatio(true);
        can.fitHeightProperty().bind(trash.heightProperty().multiply(CAN_HEIGHT));

        getChildren().addAll(attackButton, codeBlocksLabel, codeBlocks, trash);
    }

    public void setOnAttack(Runnable action) {
        attackButton.setOnAction(e -> action.run());
    }

    // The action gets the slot of the ability dropped in the trash
    public void setOnAbilityTrashed(Consumer<Integer> action) {
        trash.setOnDragEntered(e -> {
            if (isAbility(e)) {
                can.setImage(OPEN_CAN);
            }
        });
        trash.setOnDragExited(e -> can.setImage(CLOSED_CAN)); // also runs after a drop
        trash.setOnDragOver(e -> {
            if (isAbility(e)) {
                e.acceptTransferModes(TransferMode.MOVE);
            }
        });
        trash.setOnDragDropped(e -> {
            e.setDropCompleted(true);
            action.accept(Integer.valueOf(e.getDragboard().getString()));
        });
    }

    // True for an ability from the terminal, false for a Code Block
    private boolean isAbility(DragEvent drag) {
        return drag.getGestureSource() instanceof Text;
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
        SnapshotParameters clear = new SnapshotParameters();
        clear.setFill(Color.TRANSPARENT); // only the block, not a white square around it
        drag.setDragView(block.snapshot(clear, null)); // the picture that follows the mouse
        ClipboardContent content = new ClipboardContent();
        content.putString(CodeBlock.PICTURE); // JavaFX cancels the drag if it carries nothing
        drag.setContent(content);
    }
}
