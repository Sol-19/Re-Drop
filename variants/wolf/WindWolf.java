package variants.wolf;
import variants.Element;

public class WindWolf extends WolfVariant {
    @Override 
    public String name() {return "WindSlime";}
    public Element element() {return Element.WIND;}
    public int baseAttack() {return 10;}
    public int baseHp() {return 30;}
}
