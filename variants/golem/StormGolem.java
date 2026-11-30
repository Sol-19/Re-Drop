package variants.golem;
import variants.Element;

public class StormGolem extends GolemVariant {
    @Override
    public Element element() { return Element.WIND; }
    @Override
    public int baseAttack() { return 25; }
    @Override
    public int baseHp() { return 75; }
}
