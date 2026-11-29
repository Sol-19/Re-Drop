package variants.golem;
import variants.Element;

public class EarthGolem extends GolemVariant {
    @Override
    public String name() { return "EarthGolem"; }
    @Override
    public Element element() { return Element.EARTH; }
    @Override
    public int baseAttack() { return 5; }
    @Override
    public int baseHp() { return 60; }
}
