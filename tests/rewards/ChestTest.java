package tests.rewards;

import static org.junit.jupiter.api.Assertions.assertEquals;

import entities.Player;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import quiz.Question;
import quiz.Quiz;
import rewards.Chest;
import rewards.Reward;

class ChestTest {
    private final Player player = Player.getInstance();
    private final Chest chest = new Chest(
            new Question("Which pillar hides data?", List.of("Encapsulation", "Inheritance"), 0),
            new Reward(null, 2));

    @BeforeEach
    void reset() {
        while (player.getCodeBlocks() > 0) {
            player.spendCodeBlock();
        }
    }

    @Test
    void wrongAnswerStillGivesTheReward() {
        Quiz quiz = chest.newQuiz();
        quiz.answer(1);
        chest.open(quiz, player);
        assertEquals(2, player.getCodeBlocks());
    }

    @Test
    void rightAnswerGivesABonusCodeBlock() {
        Quiz quiz = chest.newQuiz();
        quiz.answer(0);
        chest.open(quiz, player);
        assertEquals(3, player.getCodeBlocks());
    }
}
