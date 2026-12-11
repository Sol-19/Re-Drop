package quiz;

import java.util.List;

public class Quiz {
    /*
    Summary:
    One attempt at a chest's quiz. It asks the questions in order and fails once the player
    gets more than MAX_MISTAKES wrong. It can only be answered once.
     */

    public static final int MAX_MISTAKES = 0;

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
