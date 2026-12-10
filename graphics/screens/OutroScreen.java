package graphics.screens;

import graphics.assets.Fonts;
import javafx.animation.Interpolator;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.CacheHint;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.util.Duration;

/*
Summary:
The last screen, after "To be continued...". The same movie as the title screen,
with the credits rolling up over it. The last line stops in the middle and stays.
To change a name, edit CREDITS: each row is a role, then the names under it.
 */
public class OutroScreen extends MovieScreen {
    private static final String[][] CREDITS = {
            {"PROJECT LEAD", "Josh Abraham Panoy"},
            {"GAME DESIGN", "Josh Abraham Panoy", "Keniel De Guzman", "Royce Albolote"},
            {"STORY & SCRIPT", "Gerald Arambulo"},
            {"PROGRAMMING: BATTLE SYSTEM", "Josh Abraham Panoy", "Keniel De Guzman", "Royce Albolote"},
            {"PROGRAMMING: GUI", "Royce Albolote", "Josh Abraham Panoy"},
            {"CHARACTER & MONSTER ART", "Steven Arcallo"},
            {"BACKGROUNDS & SCENERY", "Steven Arcallo"},
            {"UI ART", "Keniel De Guzman", "+ outside sources"},
            {"OMNIS ENTRIES", "Gerald Arambulo"},
            {"SOUND & MUSIC", "Gerald Arambulo", "Keniel De Guzman", "+ outside sources"},
            {"QUIZ QUESTIONS", "Keniel De Guzman"},
            {"TESTING & BALANCING", "Keniel De Guzman", "Josh Abraham Panoy", "Royce Albolote"},
            {"OUTSIDE SOURCES", "Pixabay", "Pinterest", "DaFont"},
            {"SPECIAL THANKS", "God, for guiding us on our journey",
                    "Ma'am Kyzlyr Manejo, for the opportunity to showcase our skills"},
    };
    private static final String LAST_LINE = "Thank you for playing!";

    private static final double TITLE_SIZE = 96;
    private static final double TITLE_OUTLINE = 5;
    private static final double ROLE_SIZE = 40;
    private static final double ROLE_OUTLINE = 3;
    private static final double NAME_SIZE = 30;
    private static final double NAME_OUTLINE = 2;
    private static final double LAST_LINE_SIZE = 64;
    private static final double LAST_LINE_OUTLINE = 4;
    private static final double NAME_SPACING = 6; // between a role and its names
    private static final double SECTION_SPACING = 56; // between one role and the next
    private static final double ROLL_SPEED = 60; // how fast the credits move up, in pixels each second

    private final VBox credits = creditsColumn();
    private final Text lastLine = outlinedText(LAST_LINE, Fonts.TITLE, LAST_LINE_SIZE, LAST_LINE_OUTLINE);
    private final TranslateTransition roll = new TranslateTransition(Duration.ZERO, credits);

    public OutroScreen() {
        credits.getChildren().add(lastLine);
        credits.setCache(true); // drawn once as a picture, so each frame only moves it (the shadows are slow to redraw)
        credits.setCacheHint(CacheHint.SPEED);
        credits.setManaged(false); // it's taller than the screen, so the screen mustn't grow to fit it
        credits.layoutXProperty().bind(widthProperty().subtract(credits.widthProperty()).divide(2)); // stays centered
        roll.setInterpolator(Interpolator.LINEAR); // the same speed all the way, like a movie's credits
        Rectangle clip = new Rectangle(); // the credits are only seen inside the screen
        clip.widthProperty().bind(widthProperty());
        clip.heightProperty().bind(heightProperty());
        setClip(clip);
        getChildren().add(credits);
    }

    // Plays the movie and rolls the credits from below the screen until the last line is in the middle.
    // Call it once the screen is on the Scene, so its height is known
    @Override
    public void play() {
        super.play();
        credits.autosize();
        double screenHeight = getScene().getHeight();
        double lastLineMiddle = credits.getHeight() - lastLine.getLayoutBounds().getHeight() / 2;
        double start = screenHeight;
        double end = screenHeight / 2 - lastLineMiddle;
        roll.setDuration(Duration.seconds((start - end) / ROLL_SPEED));
        roll.setFromY(start);
        roll.setToY(end);
        roll.playFromStart();
    }

    @Override
    public void stop() {
        super.stop();
        roll.stop();
    }

    // The title, then one heading per role with its names under it
    private static VBox creditsColumn() {
        VBox column = new VBox(SECTION_SPACING);
        column.setAlignment(Pos.CENTER);
        VBox title = new VBox(NAME_SPACING,
                outlinedText("Re:Drop", Fonts.TITLE, TITLE_SIZE, TITLE_OUTLINE),
                outlinedText("Presented by Drop54", Fonts.TEXT, NAME_SIZE, NAME_OUTLINE));
        title.setAlignment(Pos.CENTER);
        column.getChildren().add(title);
        for (String[] row : CREDITS) {
            VBox section = new VBox(NAME_SPACING, outlinedText(row[0], Fonts.TITLE, ROLE_SIZE, ROLE_OUTLINE));
            for (int i = 1; i < row.length; i++) {
                section.getChildren().add(outlinedText(row[i], Fonts.TEXT, NAME_SIZE, NAME_OUTLINE));
            }
            section.setAlignment(Pos.CENTER);
            column.getChildren().add(section);
        }
        return column;
    }
}
