package variants.wolf;
import variants.Element;

public class NormalWolf extends WolfVariant {
    @Override 
    public String name() {return "NormalWolf";}
    @Override
    public Element element() {return Element.NORMAL;}
    @Override
    public int baseAttack() {return 7;}
    @Override
    public int baseHp() {return 45;}
}
