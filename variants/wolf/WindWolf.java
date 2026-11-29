package variants.wolf;
import variants.Element;

public class WindWolf extends WolfVariant {
    @Override 
    public String name() {return "WindWolf";}
    public Element element() {return Element.WIND;}
    public int baseAttack() {return 10;}
    public int baseHp() {return 30;}
}
