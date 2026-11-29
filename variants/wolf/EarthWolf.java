package variants.wolf;
import variants.Element;

public class EarthWolf extends WolfVariant {
    @Override 
    public String name() {return "EarthWolf";}
    public Element element() {return Element.EARTH;}
    public int baseAttack() {return 5;}
    public int baseHp() {return 60;}
}
