package variants.ghoul;
import abilities.Ability;
import java.util.List;
import variants.Element;
import variants.Variant;

public abstract class GhoulVariant extends Variant {
    // Every Ghoul variant passes "Ghoul" as its species, so no ghoul can get it wrong.
    protected GhoulVariant(Element element, int baseHp, int baseAttack, List<Ability> startingAbilities) {
        super("Ghoul", element, baseHp, baseAttack, startingAbilities);
    }
}

