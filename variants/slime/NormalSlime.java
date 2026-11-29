package variants.slime;
import variants.Element;

public class NormalSlime extends SlimeVariant {
    @Override 
    public String name() {return "NormalSlime";}
    @Override
    public Element element() {return Element.NORMAL;}
    @Override
    public int baseAttack() {return 7;}
    @Override
    public int baseHp() {return 45;}
}
