package variants.ghoul;
import variants.Element;
import abilities.Ability;
import abilities.buffs.*;
import java.util.List;

public class WailingGhoul extends GhoulVariant {
    @Override
    public Element element() { return Element.WIND; }
    @Override
    public int baseAttack() { return 15; }
    @Override
    public int baseHp() { return 45; }
    @Override
    public List<Ability> startingAbilities() {return List.of(new Revive(), new DoubleStrike());}
}
