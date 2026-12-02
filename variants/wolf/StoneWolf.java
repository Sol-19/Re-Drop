package variants.wolf;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class StoneWolf extends WolfVariant {
    private static final int BASE_HP = 120;
    private static final int BASE_ATTACK = 10;

    public StoneWolf() {
        super(Element.EARTH, BASE_HP, BASE_ATTACK, List.of(new Empower(), new DoubleStrike(), new Guard()));
    }
}
