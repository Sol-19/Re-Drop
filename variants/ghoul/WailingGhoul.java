package variants.ghoul;
import variants.Element;

public class WailingGhoul extends GhoulVariant {
    @Override
    public Element element() { return Element.WIND; }
    @Override
    public int baseAttack() { return 15; }
    @Override
    public int baseHp() { return 45; }
}
