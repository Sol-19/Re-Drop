package variants.slime;
import variants.Element;

public class WaterSlime extends SlimeVariant {
    @Override 
    public String name() {return "WaterSlime";}
    @Override
    public Element element() {return Element.WATER;}
    @Override
    public int baseAttack() {return 6;}
    @Override
    public int baseHp() {return 50;}
}
