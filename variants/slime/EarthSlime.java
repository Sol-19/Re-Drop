package variants.slime;
import variants.Element;

public class EarthSlime extends SlimeVariant {
    @Override 
    public String name() {return "EarthSlime";}
    @Override
    public Element element() {return Element.EARTH;}
    @Override
    public int baseAttack() {return 5;}
    @Override
    public int baseHp() {return 60;}
}
