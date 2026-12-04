package quiz;

import java.util.List;

public class Quiz {
    /*
    Summary:
    One attempt at a chest's quiz. It asks the questions in order and counts the wrong answers.
    The player may get MAX_MISTAKES wrong; the one after that fails the quiz.
    A wrong answer still moves on to the next question.

    A quiz is used up once it is passed or failed. A failed quiz means no reward:
    the player doesn't get a second try at the same chest.
    It never prints anything: the screen asks it for the current question and shows it.
     */

    public static final int MAX_MISTAKES = 2;

    private final List<Question> questions;
    private int current = 0;
    private int mistakes = 0;
    private QuizStatus status = QuizStatus.ONGOING;

    public Quiz(List<Question> questions) {
        if (questions == null || questions.isEmpty()) {
            throw new IllegalArgumentException("A quiz needs at least one question");
        }
        this.questions = List.copyOf(questions);
    }

    // The question to show now. Only while the quiz is ONGOING.
    public Question getCurrentQuestion() {
        if (isOver()) {
            throw new IllegalStateException("The quiz is over");
        }
        return questions.get(current);
    }

    // Answers the current question by the position of the choice. Returns true if it was right.
    public boolean answer(int choice) {
        Question question = getCurrentQuestion();
        boolean correct = question.isCorrect(choice);
        if (!correct) {
            mistakes++;
        }
        current++;
        if (mistakes > MAX_MISTAKES) {
            status = QuizStatus.FAILED;
        } else if (current == questions.size()) {
            status = QuizStatus.PASSED;
        }
        return correct;
    }

    public QuizStatus getStatus() {
        return status;
    }

    public boolean isOver() {
        return status != QuizStatus.ONGOING;
    }

    public boolean isPassed() {
        return status == QuizStatus.PASSED;
    }

    public int getMistakes() {
        return mistakes;
    }

    public int getMistakesLeft() {
        return Math.max(0, MAX_MISTAKES - mistakes);
    }

    // For "Question 2 of 5"
    public int getQuestionNumber() {
        return Math.min(current + 1, questions.size());
    }

    public int getQuestionCount() {
        return questions.size();
    }
}

/* new StoryStep(SLIME, "CHEST", null,
    new Chest(
        List.of(new Question("What does a class describe?",
                List.of("An object's blueprint", "A single number", "A file name"), 0)),
        new Reward(new EarthHammer(), 3)),
    List.of(
        new Line("Player", "YESS! Napatay ko s'ya!")
        // ...your other lines
    )), smth like this usage create new chest with a list of questions and a reward, then the player can answer the questions and get the reward if they pass auto comments bruh
*/