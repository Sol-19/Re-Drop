package variants.ghoul;
import variants.Element;

public class FireGhoul extends GhoulVariant {
    @Override
    public String name() { return "FireGhoul"; }
    @Override
    public Element element() { return Element.FIRE; }
    @Override
    public int baseAttack() { return 12; }
    @Override
    public int baseHp() { return 60; }
}
