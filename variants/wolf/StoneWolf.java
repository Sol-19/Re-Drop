package variants.wolf;
import variants.Element;

public class StoneWolf extends WolfVariant {
    @Override
    public Element element() {return Element.EARTH;}
    @Override
    public int baseAttack() {return 10;}
    @Override
    public int baseHp() {return 120;}
}
