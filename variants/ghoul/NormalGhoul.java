package variants.ghoul;
import variants.Element;
import abilities.Ability;
import abilities.buffs.*;
import java.util.List;

public class NormalGhoul extends GhoulVariant {
    @Override
    public Element element() { return Element.NORMAL; }
    @Override
    public int baseAttack() { return 11; }
    @Override
    public int baseHp() { return 68; }
    @Override
    public List<Ability> startingAbilities() {return List.of(new Regeneration(), new Weaken());}
}
