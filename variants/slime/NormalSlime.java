package variants.slime;
import variants.Element;
import abilities.Ability;
import abilities.buffs.*;
import java.util.List;

public class NormalSlime extends SlimeVariant {
    @Override
    public Element element() {return Element.NORMAL;}
    @Override
    public int baseAttack() {return 7;}
    @Override
    public int baseHp() {return 45;}
    @Override
    public List<Ability> startingAbilities() {return List.of(new DoubleStrike());}
}
