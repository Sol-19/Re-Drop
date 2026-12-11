package graphics.assets;

import javafx.scene.text.Font;

/*
Summary:
Loads the game's fonts from graphics/assets/fonts. JavaFX then knows each one by its family name,
which is what these constants hold. Example: Font.font(Fonts.TEXT, 22)
The terminal doesn't use them: its code needs letters that are easy to tell apart.
 */
public class Fonts {
    public static final String TEXT = load("pixel-operator");
    public static final String TITLE = load("pixel-warden"); // only for big headings, it's hard to read when small

    // For setStyle(). A screen passes its font on to everything inside it
    public static final String TEXT_STYLE = "-fx-font-family: '" + TEXT + "'; -fx-font-size: 20;";
    public static final String HEADING_STYLE = "-fx-font-family: '" + TITLE + "'; -fx-font-size: 36;";

    static {
        load("pixel-operator-bold"); // the same family as TEXT, used when a text is bold
    }

    private Fonts() {
        // only holds the fonts, never created
    }

    // Returns the font's family name. The size doesn't matter here, each text sets its own
    private static String load(String name) {
        String url = Fonts.class.getResource("/graphics/assets/fonts/" + name + ".ttf").toExternalForm();
        return Font.loadFont(url, 0).getFamily();
    }
}
