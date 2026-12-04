package graphics.panels;

import abilities.Ability;
import entities.Monster;
import javafx.geometry.Insets;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

/*
Summary:
Shows the monster as a Java class: its variant after "extends" and its abilities after "implements".
The underlined parts are the ones the player can edit.
 */
public class TerminalPanel extends TextFlow {
    private static final Font CODE_FONT = Font.font("Monospaced", 16);

    public TerminalPanel() {
        setStyle("-fx-border-color: #404040; -fx-border-width: 3;");
        setPadding(new Insets(10));
        // The row decides its size, so long code never squeezes the other panels
        setMinHeight(0);
        setPrefSize(0, 0);
    }

    // Call this again whenever the monster's variant or abilities change
    public void showMonster(Monster monster) {
        String variant = monster.getVariant().getName();

        getChildren().clear();
        addCode("class " + monster.getSpecies() + "_01 extends ");
        addEditable(variant);
        addCode("\n        implements");
        addAbilities(monster);
        addCode(" {\n\n    // inherited from " + variant + ":\n    // element = " + monster.getElement() + "\n}");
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

    private void addEditable(String code) {
        addCode(code).setUnderline(true);
    }

    private Text addCode(String code) {
        Text text = new Text(code);
        text.setFont(CODE_FONT);
        getChildren().add(text);
        return text;
    }
}
