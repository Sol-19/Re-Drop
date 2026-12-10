package graphics.panels.battle;

import abilities.Ability;
import entities.Monster;
import graphics.assets.CodeBlock;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.scene.control.TextField;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.KeyCode;
import javafx.scene.input.TransferMode;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

/*
Summary:
Shows the monster as a Java class: its variant after "extends", its abilities after "implements",
and its element, HP and attack as fields.
The underlined parts are the ones the player can edit. Dropping a Code Block on one
turns it into a text box for the new name. The abilities can also be dragged to the trash.
 */
public class TerminalPanel extends TextFlow {
    private static final Font CODE_FONT = Font.font("Monospaced", 22);
    private static final String OPEN_SLOT = "___";

    private Consumer<String> onVariantTyped;
    private BiConsumer<Integer, String> onAbilityTyped;

    public TerminalPanel() {
        setStyle("-fx-border-color: #404040; -fx-border-width: 3;");
        setPadding(new Insets(10));
        // The row decides its size, so long code never squeezes the other panels
        setMinHeight(0);
        setPrefSize(0, 0);
    }

    // The action gets the name the player typed
    public void setOnVariantTyped(Consumer<String> action) {
        onVariantTyped = action;
    }

    // The action gets the slot and the name the player typed
    public void setOnAbilityTyped(BiConsumer<Integer, String> action) {
        onAbilityTyped = action;
    }

    // Call this again whenever the monster's variant, abilities or HP change
    public void showMonster(Monster monster) {
        String variant = monster.getVariant().getName();

        getChildren().clear();
        addCode("class " + monster.getSpecies() + "_01 extends ");
        acceptCodeBlock(addEditable(variant), name -> onVariantTyped.accept(name));
        addCode("\n        implements");
        addAbilities(monster);
        addCode(" {\n\n");
        addFields(monster);
        addCode("}");
    }

    // Only for show: the fields have no underline, so the player can't edit them
    private void addFields(Monster monster) {
        addCode("    Element element = " + monster.getElement() + ";\n"
                + "    int maxHp = " + monster.getMaxHealthPoints() + ";\n"
                + "    int hp = " + monster.getHealthPoints() + ";\n"
                + "    int attack = " + monster.getAttackPoints() + ";\n");
    }

    // Dropping a Code Block on the code lets the player type a new name for it
    private void acceptCodeBlock(Text code, Consumer<String> onTyped) {
        code.setPickOnBounds(true); // the gaps between the letters count too
        code.setOnDragOver(e -> {
            if (e.getGestureSource() instanceof CodeBlock) {
                e.acceptTransferModes(TransferMode.MOVE);
            }
        });
        code.setOnDragDropped(e -> {
            e.setDropCompleted(true);
            typeName(code, onTyped);
        });
    }

    // Swaps the code for a text box. Enter sends the new name, Esc cancels
    private void typeName(Text code, Consumer<String> onTyped) {
        int position = getChildren().indexOf(code);
        TextField input = new TextField();
        input.setFont(CODE_FONT);
        input.setOnAction(e -> {
            getChildren().set(position, code);
            if (!input.getText().isBlank()) {
                onTyped.accept(input.getText().trim());
            }
        });
        input.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                getChildren().set(position, code);
            }
        });
        getChildren().set(position, input);
        input.requestFocus();
    }

    // Example: Guard, ___, ___ (each blank is an open slot a Code Block can be dropped on)
    private void addAbilities(Monster monster) {
        String separator = " ";
        for (int slot = 1; slot <= monster.getSlotCount(); slot++) {
            Ability ability = monster.getAbility(slot);
            addCode(separator);
            if (ability == null) {
                addSlot(slot, OPEN_SLOT);
            } else {
                makeDraggable(addSlot(slot, ability.getName()), slot);
            }
            separator = ", ";
        }
    }

    private Text addSlot(int slot, String code) {
        Text text = addEditable(code);
        acceptCodeBlock(text, name -> onAbilityTyped.accept(slot, name));
        return text;
    }

    // Lets the player drag an ability to the trash. The drag carries its slot
    private void makeDraggable(Text ability, int slot) {
        ability.setOnDragDetected(e -> {
            Dragboard drag = ability.startDragAndDrop(TransferMode.MOVE);
            drag.setDragView(ability.snapshot(null, null)); // the picture that follows the mouse
            ClipboardContent content = new ClipboardContent();
            content.putString(String.valueOf(slot));
            drag.setContent(content);
        });
    }

    private Text addEditable(String code) {
        Text text = addCode(code);
        text.setUnderline(true);
        return text;
    }

    private Text addCode(String code) {
        Text text = new Text(code);
        text.setFont(CODE_FONT);
        getChildren().add(text);
        return text;
    }
}
