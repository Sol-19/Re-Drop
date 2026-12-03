package exceptions;

public class InvalidEditException extends RuntimeException {
    /*
    Summary:
    Thrown when an ability edit breaks a rule in Omnis: an unknown ability name,
    or an ability the monster's species can't have.
    In battle, the first one warns and the second one glitches the monster.
     */
    public InvalidEditException(String message) {
        super(message);
    }
}
