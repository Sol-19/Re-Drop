package variants.wolf;
import variants.Element;

public class WaterWolf extends WolfVariant {
    @Override 
    public String name() {return "WaterWolf";}
    @Override
    public Element element() {return Element.WATER;}
    @Override
    public int baseAttack() {return 12;}
    @Override
    public int baseHp() {return 100;}
}
