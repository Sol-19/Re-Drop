package rewards;

import entities.Player;
import java.util.List;
import quiz.Question;
import quiz.Quiz;

/*
Summary:
A chest in a scene: the questions that lock it and the reward inside.
The scene writes both. It never changes, so a scene can keep it as constant data.
The reward only comes out through open(), which refuses unless the quiz was passed,
so a skipped or failed quiz gives nothing.
newQuiz() is called once, when the player reaches the chest. The story step ends
after the quiz either way (passed or failed), so a chest is never opened twice
and a failed quiz can't be tried again.
 */

public final class Chest {
    private final List<Question> questions;
    private final Reward reward;

    public Chest(List<Question> questions, Reward reward) {
        if (questions == null || questions.isEmpty() || reward == null) {
            throw new IllegalArgumentException("A chest needs questions and a reward");
        }
        this.questions = List.copyOf(questions);
        this.reward = reward;
    }

    // The quiz that guards this chest, with the mistake counter at 0
    public Quiz newQuiz() {
        return new Quiz(questions);
    }

    // Gives the reward for a passed quiz. Returns the line to show, e.g. "Earth Hammer + 3 Code Blocks".
    public String open(Quiz quiz, Player player) {
        if (quiz == null || !quiz.isPassed()) {
            throw new IllegalStateException("The quiz hasn't been passed");
        }
        return reward.giveTo(player);
    }
}