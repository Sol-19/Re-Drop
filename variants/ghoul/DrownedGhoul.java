package variants.ghoul;
import variants.Element;
import abilities.Ability;
import abilities.buffs.*;
import java.util.List;

public class DrownedGhoul extends GhoulVariant {
    @Override
    public Element element() { return Element.WATER; }
    @Override
    public int baseAttack() { return 9; }
    @Override
    public int baseHp() { return 75; }
    @Override
    public List<Ability> startingAbilities() {return List.of(new Regeneration(), new Weaken());}
}
