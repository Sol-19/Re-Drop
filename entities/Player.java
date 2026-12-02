package entities;

public class Player extends Entity{
    /*
    Summary:
    This is a class for the Player. Its starting stats are the constants below.
     */
    private static final int STARTING_HP = 100;
    private static final int STARTING_ATTACK = 10;

    public Player(){
        super(STARTING_HP, STARTING_ATTACK);
    }

    @Override
    public String toString() {
        return "HP: " + getHealthPoints() + "\n"
             + "Attack: " + getAttackPoints();
    }
}
