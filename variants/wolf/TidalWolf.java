package variants.wolf;
import variants.Element;

public class TidalWolf extends WolfVariant {
    @Override
    public Element element() {return Element.WATER;}
    @Override
    public int baseAttack() {return 12;}
    @Override
    public int baseHp() {return 100;}
}
