package quiz;

public enum QuizStatus {
    /*
    Summary:
    ONGOING: there are still questions to answer
    PASSED:  every question was answered, with no more than MAX_MISTAKES wrong answers
    FAILED:  one wrong answer too many
     */
    ONGOING,
    PASSED,
    FAILED
}