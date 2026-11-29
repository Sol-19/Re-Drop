package variants.slime;
import variants.Element;

public class FireSlime extends SlimeVariant {
    @Override 
    public String name() {return "FireSlime";}
    @Override
    public Element element() {return Element.FIRE;}
    @Override
    public int baseAttack() {return 8;}
    @Override
    public int baseHp() {return 40;}

}
 