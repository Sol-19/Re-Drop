package variants.wolf;
import variants.Element;

public class WindWolf extends WolfVariant {
    @Override 
    public String name() {return "WindWolf";}
    @Override
    public Element element() {return Element.WIND;}
    @Override
    public int baseAttack() {return 10;}
    @Override
    public int baseHp() {return 30;}
}
