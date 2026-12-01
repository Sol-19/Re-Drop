package variants.slime;
import variants.Element;
import abilities.Ability;
import abilities.buffs.*;
import java.util.List;

public class MagmaSlime extends SlimeVariant {
    @Override
    public Element element() {return Element.FIRE;}
    @Override
    public int baseAttack() {return 8;}
    @Override
    public int baseHp() {return 40;}
    @Override
    public List<Ability> startingAbilities() {return List.of(new Reflect());}

}
 