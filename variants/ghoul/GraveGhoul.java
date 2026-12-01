package variants.ghoul;
import variants.Element;
import abilities.Ability;
import abilities.buffs.*;
import java.util.List;

public class GraveGhoul extends GhoulVariant {
    @Override
    public Element element() { return Element.EARTH; }
    @Override
    public int baseAttack() { return 8; }
    @Override
    public int baseHp() { return 90; }
    @Override
    public List<Ability> startingAbilities() {return List.of(new Revive(), new Weaken());}
}
