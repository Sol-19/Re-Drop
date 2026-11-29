package variants.wolf;
import variants.Element;

public class EarthWolf extends WolfVariant {
    @Override 
    public String name() {return "EarthWolf";}
    @Override
    public Element element() {return Element.EARTH;}
    @Override
    public int baseAttack() {return 10;}
    @Override
    public int baseHp() {return 120;}
}
