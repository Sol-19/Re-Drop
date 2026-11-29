package variants.wolf;
import variants.Element;

public class FireWolf extends WolfVariant {
    @Override 
    public String name() {return "FireWolf";}
    public Element element() {return Element.FIRE;}
    public int baseAttack() {return 8;}
    public int baseHp() {return 40;}

}
 