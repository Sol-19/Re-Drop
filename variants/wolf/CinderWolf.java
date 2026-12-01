package variants.wolf;
import variants.Element;
import abilities.Ability;
import abilities.buffs.*;
import java.util.List;

public class CinderWolf extends WolfVariant {
    @Override 
    public Element element() {return Element.FIRE;}
    @Override 
    public int baseAttack() {return 16;}
    @Override 
    public int baseHp() {return 80;}
    @Override
    public List<Ability> startingAbilities() {return List.of(new Empower(), new DoubleStrike(), new Counter());}

}
 