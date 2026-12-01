package variants.wolf;
import variants.Element;
import abilities.Ability;
import abilities.buffs.*;
import java.util.List;

public class StoneWolf extends WolfVariant {
    @Override
    public Element element() {return Element.EARTH;}
    @Override
    public int baseAttack() {return 10;}
    @Override
    public int baseHp() {return 120;}
    @Override
    public List<Ability> startingAbilities() {return List.of(new Empower(), new DoubleStrike(), new Guard());}
}
