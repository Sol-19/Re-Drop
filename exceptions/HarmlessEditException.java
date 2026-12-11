package exceptions;

public class HarmlessEditException extends RuntimeException {
    /*
    Summary:
    Thrown when an edit is a harmless mistake, like a wrong slot or a duplicate ability.
    The battle refuses it for free, unlike a real rule break.
     */
    public HarmlessEditException(String message) {
        super(message);
    }
}
