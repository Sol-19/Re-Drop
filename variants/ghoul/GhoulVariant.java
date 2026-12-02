package variants.ghoul;
import variants.Element;
import variants.Species;
import variants.Variant;

public abstract class GhoulVariant extends Variant {
    // Every Ghoul variant passes Species.GHOUL, so no ghoul can get it wrong.
    protected GhoulVariant(Element element, int baseHp, int baseAttack) {
        super(Species.GHOUL, element, baseHp, baseAttack);
    }
}

