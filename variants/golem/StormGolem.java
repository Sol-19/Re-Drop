package variants.golem;
import variants.Element;
import abilities.Ability;
import abilities.buffs.*;
import java.util.List;

public class StormGolem extends GolemVariant {
    @Override
    public Element element() { return Element.WIND; }
    @Override
    public int baseAttack() { return 25; }
    @Override
    public int baseHp() { return 75; }
    @Override
    public List<Ability> startingAbilities() {return List.of(new Guard(), new Reflect(), new Restore(), new Endure());}
}
