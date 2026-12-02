package variants.wolf;
import variants.Element;
import variants.Species;
import variants.Variant;

public abstract class WolfVariant extends Variant {
    // Every Wolf variant passes Species.WOLF, so no wolf can get it wrong.
    protected WolfVariant(Element element, int baseHp, int baseAttack) {
        super(Species.WOLF, element, baseHp, baseAttack);
    }
}

