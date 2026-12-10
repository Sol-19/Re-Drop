package rewards;

import entities.Player;
import java.util.List;
import quiz.Question;
import quiz.Quiz;

/*
Summary:
A chest in a scene: the one question that guards it and the reward inside.
The scene writes both. It never changes, so a scene can keep it as constant data.
The reward comes out through open() once the quiz is answered. Right or wrong, the player
gets the reward, since the story needs the weapon; a right answer adds QUIZ_BONUS Code Blocks.
newQuiz() is called once, when the player reaches the chest. The story step ends
after the quiz, so a chest is never opened twice and its question can't be tried again.
 */

public final class Chest {
    public static final int QUIZ_BONUS = 1; // Code Blocks for a right answer

    private final Question question;
    private final Reward reward;

    public Chest(Question question, Reward reward) {
        if (question == null || reward == null) {
            throw new IllegalArgumentException("A chest needs a question and a reward");
        }
        this.question = question;
        this.reward = reward;
    }

    public Question getQuestion() {
        return question;
    }

    // The quiz that guards this chest, not answered yet
    public Quiz newQuiz() {
        return new Quiz(List.of(question));
    }

    // Gives the reward, plus the bonus for a right answer.
    // Returns the line to show, e.g. "Earth Hammer + 3 Code Blocks + 1 bonus Code Block".
    public String open(Quiz quiz, Player player) {
        if (quiz == null || !quiz.isOver()) {
            throw new IllegalStateException("The quiz hasn't been answered");
        }
        String text = reward.giveTo(player);
        if (quiz.isPassed()) {
            player.addCodeBlocks(QUIZ_BONUS);
            text += " + " + QUIZ_BONUS + " bonus Code Block";
        }
        return text;
    }
}
