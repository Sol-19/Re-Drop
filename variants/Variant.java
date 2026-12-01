package variants;
import abilities.Ability;
import java.util.List;

public abstract class Variant {
    /*
    The variant's name is always its class name, so the two can never disagree.
    Renaming the class (e.g. MagmaSlime -> MagmaSlime) renames the variant too.
     */
    public final String name() { return getClass().getSimpleName(); }
    public abstract String species();
    public abstract Element element();
    public abstract int baseHp();
    public abstract int baseAttack();
    public abstract List<Ability> startingAbilities();
}
