package variants.slime;
import variants.Element;

public class WindSlime extends SlimeVariant {
    @Override 
    public String name() {return "WindSlime";}
    @Override
    public Element element() {return Element.WIND;}
    @Override
    public int baseAttack() {return 10;}
    @Override
    public int baseHp() {return 30;}
}
