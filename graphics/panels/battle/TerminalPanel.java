package graphics.panels.battle;

import abilities.Ability;
import entities.Monster;
import graphics.assets.CodeBlock;
import graphics.assets.Sprites;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.TextField;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.KeyCode;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.Background;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderImage;
import javafx.scene.layout.BorderRepeat;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

/*
Summary:
A terminal window that shows the monster as a Java class: its variant after "extends", its abilities after "implements",
and its element, HP and attack as fields.
The underlined parts are the ones the player can edit. Dropping a Code Block on one
turns it into a text box for the new name. The abilities can also be dragged to the trash.
 */
public class TerminalPanel extends StackPane {
    private static final Font CODE_FONT = Font.font("Monospaced", 22);
    private static final String OPEN_SLOT = "___";

    // The parts of terminal.png that never stretch: the title bar, the buttons on its right, and the corners
    private static final BorderWidths WINDOW_EDGES = new BorderWidths(112, 232, 32, 32);
    // The same parts on the screen, at half their size
    private static final BorderWidths WINDOW_EDGES_SHOWN = new BorderWidths(56, 116, 16, 16);
    private static final Color WINDOW_COLOR = Color.web("#C0C0C0"); // the same gray as in terminal.png (the trash can's gray)
    private static final Insets CODE_PADDING = new Insets(62, 16, 10, 16); // starts below the title bar

    private static final Insets SIDES = new Insets(0, 8, 0, 8); // the black lines on the left and right

    private final TextFlow codeArea = new TextFlow();

    private Consumer<String> onVariantTyped;
    private BiConsumer<Integer, String> onAbilityTyped;

    public TerminalPanel() {
        // The window is behind the code, so the code can use the space under the buttons
        Region window = new Region();
        window.setBorder(new Border(new BorderImage(Sprites.loadUnscaled("terminal"),
                WINDOW_EDGES_SHOWN, Insets.EMPTY, WINDOW_EDGES, true, BorderRepeat.STRETCH, BorderRepeat.STRETCH)));
        codeArea.setPadding(CODE_PADDING);
        codeArea.setMinHeight(0);
        getChildren().addAll(window, codeArea);

        // Black on both sides separates it from the panels next to it. It also goes behind the window,
        // so it fills the gaps around the rounded corners
        setBackground(Background.fill(Color.BLACK));
        setPadding(SIDES);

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

    // Call this again whenever the monster's variant, abilities or HP change.
    // The class name is what comes after "class", for example Ghoul_01
    public void showMonster(Monster monster, String className) {
        String variant = monster.getVariant().getName();

        codeArea.getChildren().clear();
        addCode("class " + className + " extends ");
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
        int position = codeArea.getChildren().indexOf(code);
        TextField input = new TextField();
        input.setFont(CODE_FONT);
        input.setOnAction(e -> {
            codeArea.getChildren().set(position, code);
            if (!input.getText().isBlank()) {
                onTyped.accept(input.getText().trim());
            }
        });
        input.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                codeArea.getChildren().set(position, code);
            }
        });
        codeArea.getChildren().set(position, input);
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
            SnapshotParameters picture = new SnapshotParameters();
            picture.setFill(WINDOW_COLOR); // so the black code is readable outside the terminal
            drag.setDragView(ability.snapshot(picture, null)); // the picture that follows the mouse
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
        text.setFill(Color.BLACK);
        codeArea.getChildren().add(text);
        return text;
    }
}
