package variants.ghoul;
import variants.Element;

public class EmberGhoul extends GhoulVariant {
    @Override
    public Element element() { return Element.FIRE; }
    @Override
    public int baseAttack() { return 12; }
    @Override
    public int baseHp() { return 60; }
}
