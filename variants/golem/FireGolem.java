package variants.golem;
import variants.Element;

public class FireGolem extends GolemVariant {
    @Override
    public String name() { return "FireGolem"; }
    @Override
    public Element element() { return Element.FIRE; }
    @Override
    public int baseAttack() { return 8; }
    @Override
    public int baseHp() { return 40; }
}
