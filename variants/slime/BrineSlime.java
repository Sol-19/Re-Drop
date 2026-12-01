package variants.slime;
import variants.Element;
import abilities.Ability;
import abilities.buffs.*;
import java.util.List;

public class BrineSlime extends SlimeVariant {
    @Override
    public Element element() {return Element.WATER;}
    @Override
    public int baseAttack() {return 6;}
    @Override
    public int baseHp() {return 50;}
    @Override
    public List<Ability> startingAbilities() {return List.of(new DoubleStrike());}
}
