package abilities.buffs;
import abilities.BaseAbility;

public abstract class Buff extends BaseAbility {
    /*
    Summary:
    A good ability for the monster (a Gift in Omnis).
    Effect methods will be added here once the battle loop exists.
     */
    protected Buff(String description) {
        super(description);
    }
}
