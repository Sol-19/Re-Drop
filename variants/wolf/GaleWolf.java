package variants.wolf;
import variants.Element;
import abilities.Ability;
import abilities.buffs.*;
import java.util.List;

public class GaleWolf extends WolfVariant {
    @Override
    public Element element() {return Element.WIND;}
    @Override
    public int baseAttack() {return 20;}
    @Override
    public int baseHp() {return 60;}
    @Override
    public List<Ability> startingAbilities() {return List.of(new Guard(), new DoubleStrike(), new Counter());}
}
