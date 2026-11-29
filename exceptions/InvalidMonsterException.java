package exceptions;

public class InvalidMonsterException extends RuntimeException{
    /*
    Summary:
    Thrown when you try to create a monster that does not exist, either an unknown
    monster type in MonsterFactory, changing a the species of another monster, or an unknown element in a monster's constructor.
     */
    public InvalidMonsterException(String message){
        super(message);
    }

    public InvalidMonsterException(){
        this("No message was entered when this exception was thrown");
    }
}
