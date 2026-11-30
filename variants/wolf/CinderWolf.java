package variants.wolf;
import variants.Element;

public class CinderWolf extends WolfVariant {
    @Override 
    public Element element() {return Element.FIRE;}
    @Override 
    public int baseAttack() {return 16;}
    @Override 
    public int baseHp() {return 80;}

}
 