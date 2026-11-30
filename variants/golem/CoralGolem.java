package variants.golem;
import variants.Element;

public class CoralGolem extends GolemVariant {
    @Override
    public Element element() { return Element.WATER; }
    @Override
    public int baseAttack() { return 15; }
    @Override
    public int baseHp() { return 125; }
}
