package graphics.assets;

import javafx.geometry.Pos;
import javafx.scene.control.Label;

/*
Summary:
One Code Block, drawn as a { } box.
 */
public class CodeBlock extends Label {
    private static final int SIZE = 46;

    public CodeBlock() {
        super("{ }");
        setStyle("-fx-border-color: #c0c0c0;");
        setAlignment(Pos.CENTER);
        setMinSize(SIZE, SIZE);
    }
}
