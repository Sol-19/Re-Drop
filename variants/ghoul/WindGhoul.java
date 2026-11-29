package variants.ghoul;
import variants.Element;

public class WindGhoul extends GhoulVariant {
    @Override
    public String name() { return "WindGhoul"; }
    @Override
    public Element element() { return Element.WIND; }
    @Override
    public int baseAttack() { return 10; }
    @Override
    public int baseHp() { return 30; }
}
