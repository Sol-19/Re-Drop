package variants.golem;
import variants.Element;
import abilities.Ability;
import abilities.buffs.*;
import java.util.List;

public class NormalGolem extends GolemVariant {
    @Override
    public Element element() { return Element.NORMAL; }
    @Override
    public int baseAttack() { return 18; }
    @Override
    public int baseHp() { return 113; }
    @Override
    public List<Ability> startingAbilities() {return List.of(new Guard(), new Reflect(), new Restore(), new Endure());}
}
