package variants.wolf;
import variants.Element;

public class NormalWolf extends WolfVariant {
    @Override 
    public String name() {return "NormalSLime";}
    public Element element() {return Element.NORMAL;}
    public int baseAttack() {return 7;}
    public int baseHp() {return 45;}
}
