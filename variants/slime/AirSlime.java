package variants.slime;
import variants.Element;
import abilities.Ability;
import abilities.buffs.*;
import java.util.List;

public class AirSlime extends SlimeVariant {
    @Override
    public Element element() {return Element.WIND;}
    @Override
    public int baseAttack() {return 10;}
    @Override
    public int baseHp() {return 30;}
    @Override
    public List<Ability> startingAbilities() {return List.of(new Regeneration());}
}
