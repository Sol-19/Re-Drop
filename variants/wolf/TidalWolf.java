package variants.wolf;
import variants.Element;
import abilities.Ability;
import abilities.buffs.*;
import java.util.List;

public class TidalWolf extends WolfVariant {
    @Override
    public Element element() {return Element.WATER;}
    @Override
    public int baseAttack() {return 12;}
    @Override
    public int baseHp() {return 100;}
    @Override
    public List<Ability> startingAbilities() {return List.of(new Empower(), new Guard(), new Counter());}
}
