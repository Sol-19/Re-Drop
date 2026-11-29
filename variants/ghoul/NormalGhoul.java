package variants.ghoul;
import variants.Element;

public class NormalGhoul extends GhoulVariant {
    @Override
    public String name() { return "NormalGhoul"; }
    @Override
    public Element element() { return Element.NORMAL; }
    @Override
    public int baseAttack() { return 7; }
    @Override
    public int baseHp() { return 45; }
}
