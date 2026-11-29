package variants.golem;
import variants.Element;

public class WaterGolem extends GolemVariant {
    @Override
    public String name() { return "WaterGolem"; }
    @Override
    public Element element() { return Element.WATER; }
    @Override
    public int baseAttack() { return 6; }
    @Override
    public int baseHp() { return 50; }
}
