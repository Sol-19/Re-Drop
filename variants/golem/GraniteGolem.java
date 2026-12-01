package variants.golem;
import variants.Element;
import abilities.Ability;
import abilities.buffs.*;
import java.util.List;

public class GraniteGolem extends GolemVariant {
    @Override
    public Element element() { return Element.EARTH; }
    @Override
    public int baseAttack() { return 13; }
    @Override
    public int baseHp() { return 150; }
    @Override
    public List<Ability> startingAbilities() {return List.of(new Guard(), new Reflect(), new Restore(), new Endure());}
}
