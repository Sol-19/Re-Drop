package variants.wolf;
import variants.Element;

public class WindWolf extends WolfVariant {
    @Override
    public Element element() {return Element.WIND;}
    @Override
    public int baseAttack() {return 20;}
    @Override
    public int baseHp() {return 60;}
}
