package variants.slime;
import variants.Element;
import abilities.Ability;
import abilities.buffs.*;
import java.util.List;

public class MudSlime extends SlimeVariant {
    @Override
    public Element element() {return Element.EARTH;}
    @Override
    public int baseAttack() {return 5;}
    @Override
    public int baseHp() {return 60;}
    @Override
    public List<Ability> startingAbilities() {return List.of(new Guard());}
}
