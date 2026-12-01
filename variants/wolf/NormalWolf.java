package variants.wolf;
import variants.Element;
import abilities.Ability;
import abilities.buffs.*;
import java.util.List;

public class NormalWolf extends WolfVariant {
    @Override
    public Element element() {return Element.NORMAL;}
    @Override
    public int baseAttack() {return 15;}
    @Override
    public int baseHp() {return 90;}
    @Override
    public List<Ability> startingAbilities() {return List.of(new Empower(), new DoubleStrike(), new Counter());}
}
