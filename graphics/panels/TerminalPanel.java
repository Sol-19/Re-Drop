package graphics.panels;

import abilities.Ability;
import entities.Monster;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.TransferMode;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

/*
Summary:
Shows the monster as a Java class: its variant after "extends" and its abilities after "implements".
The underlined parts are the ones the player can edit. Dropping a Code Block on the variant
turns it into a text box for the new name.
 */
public class TerminalPanel extends TextFlow {
    private static final Font CODE_FONT = Font.font("Monospaced", 16);

    private final Text message = new Text(); // what just happened, below the code
    private Consumer<String> onVariantTyped;

    public TerminalPanel() {
        setStyle("-fx-border-color: #404040; -fx-border-width: 3;");
        setPadding(new Insets(10));
        // The row decides its size, so long code never squeezes the other panels
        setMinHeight(0);
        setPrefSize(0, 0);

        message.setFont(CODE_FONT);
        message.setFill(Color.FIREBRICK);
    }

    // The action gets the name the player typed
    public void setOnVariantTyped(Consumer<String> action) {
        onVariantTyped = action;
    }

    public void showMessage(String text) {
        message.setText("\n\n" + text);
    }

    // Call this again whenever the monster's variant or abilities change
    public void showMonster(Monster monster) {
        String variant = monster.getVariant().getName();

        getChildren().clear();
        addCode("class " + monster.getSpecies() + "_01 extends ");
        acceptCodeBlock(addEditable(variant));
        if (!monster.getAbilities().isEmpty()) {
            addCode("\n        implements");
            addAbilities(monster);
        }
        addCode(" {\n\n    // inherited from " + variant + ":\n    // element = " + monster.getElement() + "\n}");
        getChildren().add(message);
    }

    private void acceptCodeBlock(Text variant) {
        variant.setPickOnBounds(true); // the gaps between the letters count too
        variant.setOnDragOver(e -> {
            if (e.getGestureSource() != null) { // null means it was dragged in from another program
                e.acceptTransferModes(TransferMode.MOVE);
            }
        });
        variant.setOnDragDropped(e -> {
            e.setDropCompleted(true);
            typeVariant(variant);
        });
    }

    // Swaps the variant for a text box. Enter sends the new name, Esc cancels
    private void typeVariant(Text variant) {
        int position = getChildren().indexOf(variant);
        TextField input = new TextField();
        input.setFont(CODE_FONT);
        input.setOnAction(e -> {
            getChildren().set(position, variant);
            if (!input.getText().isBlank()) {
                onVariantTyped.accept(input.getText().trim());
            }
        });
        input.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                getChildren().set(position, variant);
            }
        });
        getChildren().set(position, input);
        input.requestFocus();
    }

    // Example: Guard, Empower /* 2 open slots */
    private void addAbilities(Monster monster) {
        String separator = " ";
        for (Ability ability : monster.getAbilities()) {
            addCode(separator);
            addEditable(ability.getName());
            separator = ", ";
        }

        int openSlots = monster.getSlotCount() - monster.getAbilities().size();
        if (openSlots > 0) {
            addCode(" ");
            addEditable("/* " + openSlots + (openSlots == 1 ? " open slot */" : " open slots */"));
        }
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
