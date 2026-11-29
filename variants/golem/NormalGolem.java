package variants.golem;
import variants.Element;

public class NormalGolem extends GolemVariant {
    @Override
    public String name() { return "NormalGolem"; }
    @Override
    public Element element() { return Element.NORMAL; }
    @Override
    public int baseAttack() { return 7; }
    @Override
    public int baseHp() { return 45; }
}
