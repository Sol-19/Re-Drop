package graphics.panels;

import javafx.geometry.Pos;
import javafx.scene.control.Label;

/*
Summary:
One Code Block, drawn as a { } box. Shared, so it looks the same in exploration and in battle.
 */
public class CodeBlock extends Label {
    private static final int SIZE = 30;

    public CodeBlock() {
        super("{ }");
        setStyle("-fx-border-color: #404040;");
        setAlignment(Pos.CENTER);
        setMinSize(SIZE, SIZE);
    }
}
