package variants.golem;
import variants.Element;
import variants.Species;
import variants.Variant;

public abstract class GolemVariant extends Variant {
    // Every Golem variant passes Species.GOLEM, so no golem can get it wrong.
    protected GolemVariant(Element element, int baseHp, int baseAttack) {
        super(Species.GOLEM, element, baseHp, baseAttack);
    }
}

