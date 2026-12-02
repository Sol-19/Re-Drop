package variants.wolf;
import abilities.Ability;
import java.util.List;
import variants.Element;
import variants.Species;
import variants.Variant;

public abstract class WolfVariant extends Variant {
    // Every Wolf variant passes Species.WOLF, so no wolf can get it wrong.
    protected WolfVariant(Element element, int baseHp, int baseAttack, List<Ability> startingAbilities) {
        super(Species.WOLF, element, baseHp, baseAttack, startingAbilities);
    }
}

