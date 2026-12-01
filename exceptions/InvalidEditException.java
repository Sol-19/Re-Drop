package exceptions;

public class InvalidEditException extends RuntimeException {
    /*
    Summary:
    Thrown when an ability edit is invalid, either an unknown ability name, an ability
    the monster's species can't have, a duplicate ability, a slot that does not exist,
    or trying to change an empty slot.
     */
    public InvalidEditException(String message) {
        super(message);
    }
}