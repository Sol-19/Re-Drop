package variants.ghoul;
import variants.Element;

public class DrownedGhoul extends GhoulVariant {
    @Override
    public Element element() { return Element.WATER; }
    @Override
    public int baseAttack() { return 9; }
    @Override
    public int baseHp() { return 75; }
}
