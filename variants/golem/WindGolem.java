package variants.golem;
import variants.Element;

public class WindGolem extends GolemVariant {
    @Override
    public String name() { return "WindGolem"; }
    @Override
    public Element element() { return Element.WIND; }
    @Override
    public int baseAttack() { return 25; }
    @Override
    public int baseHp() { return 75; }
}
