package variants.ghoul;
import variants.Element;

public class WaterGhoul extends GhoulVariant {
    @Override
    public String name() { return "WaterGhoul"; }
    @Override
    public Element element() { return Element.WATER; }
    @Override
    public int baseAttack() { return 6; }
    @Override
    public int baseHp() { return 50; }
}
