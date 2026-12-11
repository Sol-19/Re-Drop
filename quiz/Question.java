package quiz;
import java.util.List;

/*
Summary:
One multiple-choice question. correctIndex is the position of the right answer, starting at 0.
 */

public record Question(String prompt, List<String> choices, int correctIndex) {
    public Question {
        if (prompt == null || prompt.isBlank()) {
            throw new IllegalArgumentException("A question needs a prompt");
        }
        if (choices == null || choices.size() < 2) {
            throw new IllegalArgumentException("A question needs at least 2 choices");
        }
        if (correctIndex < 0 || correctIndex >= choices.size()) {
            throw new IllegalArgumentException("The correct answer must be one of the choices");
        }
        choices = List.copyOf(choices);
    }

    // The prompt's rows, to say them one at a time
    public List<String> promptRows() {
        return prompt.strip().lines().toList();
    }

    public boolean isCorrect(int choice) {
        return choice == correctIndex;
    }
}