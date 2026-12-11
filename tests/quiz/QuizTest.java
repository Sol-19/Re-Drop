package tests.quiz;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import quiz.Question;
import quiz.Quiz;

class QuizTest {
    private final Question question = new Question("Which pillar hides data?",
            List.of("Encapsulation", "Inheritance"), 0);

    @Test
    void rightAnswerPasses() {
        Quiz quiz = new Quiz(List.of(question));
        quiz.answer(0);
        assertTrue(quiz.isPassed());
    }

    @Test
    void wrongAnswerFails() {
        Quiz quiz = new Quiz(List.of(question));
        quiz.answer(1);
        assertTrue(quiz.isOver());
        assertFalse(quiz.isPassed());
    }
}
