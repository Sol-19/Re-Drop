package variants.golem;
import variants.Element;
import abilities.Ability;
import abilities.buffs.*;
import java.util.List;

public class CoralGolem extends GolemVariant {
    @Override
    public Element element() { return Element.WATER; }
    @Override
    public int baseAttack() { return 15; }
    @Override
    public int baseHp() { return 125; }
    @Override
    public List<Ability> startingAbilities() {return List.of(new Guard(), new Reflect(), new Restore(), new Endure());}
}
