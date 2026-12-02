package abilities.buffs;
import abilities.Ability;

public abstract class Buff extends Ability {
    /*
    Summary:
    A good ability for the monster (a Gift in Omnis).
    Effect methods will be added here once the battle loop exists.
     */
    protected Buff(String description) {
        super(description);
    }
}
