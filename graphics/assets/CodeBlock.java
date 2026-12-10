package graphics.assets;

import javafx.scene.image.ImageView;

/*
Summary:
One Code Block, drawn with its picture (ui/code-block). The player drags it onto the terminal in battle.
 */
public class CodeBlock extends ImageView {
    public static final String PICTURE = "ui/code-block";
    private static final int SIZE = 46;

    public CodeBlock() {
        super(Sprites.loadUnscaled(PICTURE));
        setSmooth(false); // keeps the pixel art sharp
        setPreserveRatio(true);
        setFitHeight(SIZE);
    }
}
