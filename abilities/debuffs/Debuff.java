package abilities.debuffs;
import abilities.BaseAbility;

public abstract class Debuff extends BaseAbility {
    /*
    Summary:
    A bad ability for the monster (a Flaw in Omnis).
    Effect methods will be added here once the battle loop exists.
     */
    protected Debuff(String description) {
        super(description);
    }
}
