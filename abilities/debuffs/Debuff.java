package abilities.debuffs;
import abilities.Ability;

public abstract class Debuff extends Ability {
    /*
    Summary:
    A bad ability for the monster (a Flaw in Omnis).
     */
    protected Debuff(String description) {
        super(description);
    }
}
