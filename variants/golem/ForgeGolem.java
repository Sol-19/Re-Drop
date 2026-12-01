package variants.golem;
import variants.Element;
import abilities.Ability;
import abilities.buffs.*;
import java.util.List;

public class ForgeGolem extends GolemVariant {
    @Override
    public Element element() { return Element.FIRE; }
    @Override
    public int baseAttack() { return 20; }
    @Override
    public int baseHp() { return 100; }
    @Override
    public List<Ability> startingAbilities() {return List.of(new Guard(), new Reflect(), new Restore(), new Endure());}
}
