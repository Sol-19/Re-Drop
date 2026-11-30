package variants.golem;
import variants.Element;

public class GraniteGolem extends GolemVariant {
    @Override
    public Element element() { return Element.EARTH; }
    @Override
    public int baseAttack() { return 13; }
    @Override
    public int baseHp() { return 150; }
}
