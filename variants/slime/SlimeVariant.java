package variants.slime;
import variants.Element;
import variants.Species;
import variants.Variant;

public abstract class SlimeVariant extends Variant {
    // Every Slime variant passes Species.SLIME, so no slime can get it wrong.
    protected SlimeVariant(Element element, int baseHp, int baseAttack) {
        super(Species.SLIME, element, baseHp, baseAttack);
    }
}
