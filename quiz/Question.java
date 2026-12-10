package quiz;
import java.util.List;

/*
Summary:
One multiple-choice question. The scene that owns a chest writes its questions,
so the quiz logic never needs to know what they are about.
correctIndex is the position of the right answer in choices, starting at 0.
It never changes, so a scene can keep it as constant data.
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