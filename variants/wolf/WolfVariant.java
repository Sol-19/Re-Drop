package variants.wolf;
import abilities.Ability;
import java.util.List;
import variants.Element;
import variants.Variant;

public abstract class WolfVariant extends Variant {
    // Every Wolf variant passes "Wolf" as its species, so no wolf can get it wrong.
    protected WolfVariant(Element element, int baseHp, int baseAttack, List<Ability> startingAbilities) {
        super("Wolf", element, baseHp, baseAttack, startingAbilities);
    }
}

