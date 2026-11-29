package variants.ghoul;
import variants.Element;

public class EarthGhoul extends GhoulVariant {
    @Override
    public String name() { return "EarthGhoul"; }
    @Override
    public Element element() { return Element.EARTH; }
    @Override
    public int baseAttack() { return 8; }
    @Override
    public int baseHp() { return 90; }
}
