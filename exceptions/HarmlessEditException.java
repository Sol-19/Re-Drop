package exceptions;

public class HarmlessEditException extends RuntimeException {
    /*
    Summary:
    Thrown when an edit is refused but doesn't break any rule in Omnis:
    a slot that doesn't exist, an empty or a filled slot used the wrong way,
    a duplicate ability, or a monster changed into the variant it already is.

    The battle refuses these for free (no warning, no Code Block, no turn).
    A real rule break throws InvalidEditException or InvalidMonsterException instead.
    It extends RuntimeException directly, so a catch can't mix the two up.
     */
    public HarmlessEditException(String message) {
        super(message);
    }
}
