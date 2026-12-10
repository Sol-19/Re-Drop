package graphics.panels.exploration;

import graphics.assets.Fonts;
import graphics.assets.Sprites;
import graphics.assets.Wood;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderImage;
import javafx.scene.layout.BorderRepeat;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import quiz.Question;
import quiz.Quiz;

/*
Summary:
A chest's quiz on a scroll: the question and one button per choice. It can't be closed before
the player answers. After the answer it shows whether it was right, what the chest gave,
and a Continue button. It only shows what the Quiz says; whoever opens it decides what the chest gives.
 */
public class QuizPanel extends VBox {
    private static final int SPACING = 12;
    private static final int ROW_SPACING = 2; // between the choices, so the quiz fits in small windows
    private static final int PADDING = 8;
    private static final int TEXT_SIZE = 20;
    private static final int MAX_WIDTH = 800;
    private static final String TEXT_COLOR = "#3b2014"; // dark, so it's readable on the scroll
    // The parts of scroll.png that never stretch: the rolled sides and the torn edges
    private static final BorderWidths SCROLL_EDGES = new BorderWidths(20, 36, 24, 36);
    private static final Color RIGHT_COLOR = Color.web("#66bb6a");
    private static final Color WRONG_COLOR = Color.web("#ef5350");

    private final Label prompt = new Label();
    private final VBox choices = new VBox(ROW_SPACING);
    private final Label result = new Label();
    private final Label reward = new Label();
    private final Button continueButton = new Button("Continue");
    private final List<Button> choiceButtons = new ArrayList<>();

    private Quiz quiz;
    private Question question;
    private Function<Quiz, String> onAnswered;
    private Runnable onClosed;

    public QuizPanel() {
        setStyle("-fx-font-size: " + TEXT_SIZE + "; -fx-text-background-color: " + TEXT_COLOR + ";");
        setBorder(new Border(new BorderImage(Sprites.loadUnscaled("ui/scroll"),
                SCROLL_EDGES, Insets.EMPTY, SCROLL_EDGES, true, BorderRepeat.STRETCH, BorderRepeat.STRETCH)));
        setSpacing(SPACING);
        setPadding(new Insets(PADDING));
        setAlignment(Pos.CENTER);
        setMaxSize(MAX_WIDTH, Region.USE_PREF_SIZE); // only as big as what's inside
        prompt.setWrapText(true);
        prompt.setTextAlignment(TextAlignment.CENTER);
        result.setWrapText(true);
        result.setTextAlignment(TextAlignment.CENTER);
        Wood.styleButton(continueButton);
        continueButton.setFocusTraversable(false); // Z, Space and Enter go to the game, not the button
        continueButton.setOnAction(e -> close());
        Label title = new Label("Chest Quiz");
        title.setStyle(Fonts.HEADING_STYLE);
        getChildren().addAll(title, prompt, choices, result, reward, continueButton);
        setVisible(false);
    }

    // Shows the quiz. onAnswered opens the chest and returns what it gave; onClosed runs after Continue
    public void show(Quiz quiz, Function<Quiz, String> onAnswered, Runnable onClosed) {
        this.quiz = quiz;
        this.question = quiz.getCurrentQuestion();
        this.onAnswered = onAnswered;
        this.onClosed = onClosed;

        prompt.setText(question.prompt().strip()); // an empty last line would hide the line before it
        choices.getChildren().clear();
        choiceButtons.clear();
        for (int i = 0; i < question.choices().size(); i++) {
            int choice = i; // the lambda needs a variable that doesn't change
            Button button = new Button(question.choices().get(i));
            Wood.styleButton(button);
            button.setMaxWidth(Double.MAX_VALUE); // as wide as the scroll, so every choice is the same size
            button.setFocusTraversable(false);
            button.setOnAction(e -> answer(choice));
            choiceButtons.add(button);
            choices.getChildren().add(button);
        }
        choices.setMouseTransparent(false);
        result.setText("");
        reward.setText("");
        continueButton.setVisible(false);
        setVisible(true);
    }

    private void answer(int choice) {
        if (isAnswered()) {
            return; // one answer only
        }
        boolean right = quiz.answer(choice);
        choices.setMouseTransparent(true); // one answer only; the buttons keep their colors
        Wood.colorButton(choiceButtons.get(question.correctIndex()), RIGHT_COLOR);
        if (right) {
            result.setText("Correct!");
        } else {
            Wood.colorButton(choiceButtons.get(choice), WRONG_COLOR);
            result.setText("Wrong! The answer was \"" + question.choices().get(question.correctIndex()) + "\".");
        }
        reward.setText("You got: " + onAnswered.apply(quiz));
        continueButton.setVisible(true);
    }

    public boolean isOpen() {
        return isVisible();
    }

    // True once the player has answered, so the quiz can be closed
    public boolean isAnswered() {
        return quiz != null && quiz.isOver();
    }

    // Closes the quiz after it's answered. Does nothing before that
    public void close() {
        if (!isOpen() || !isAnswered()) {
            return;
        }
        setVisible(false);
        onClosed.run();
    }
}
