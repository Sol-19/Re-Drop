package exceptions;

public class InvalidMonsterException extends RuntimeException{
    /*
    Summary:
    Thrown when a variant edit breaks a rule in Omnis: an unknown variant name,
    or a variant of another species (a Slime can't become a Wolf).
    In battle, the first one warns and the second one glitches the monster.
     */
    public InvalidMonsterException(String message){
        super(message);
    }

    public InvalidMonsterException(){
        this("No message was entered when this exception was thrown");
    }
}
