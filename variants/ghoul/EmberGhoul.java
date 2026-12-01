package variants.ghoul;
import variants.Element;
import abilities.Ability;
import abilities.buffs.*;
import java.util.List;

public class EmberGhoul extends GhoulVariant {
    @Override
    public Element element() { return Element.FIRE; }
    @Override
    public int baseAttack() { return 12; }
    @Override
    public int baseHp() { return 60; }
    @Override
    public List<Ability> startingAbilities() {return List.of(new DoubleStrike(), new Weaken());}
}
