package variants.wolf;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class CinderWolf extends WolfVariant {
    private static final int BASE_HP = 80;
    private static final int BASE_ATTACK = 16;

    public CinderWolf() {
        super(Element.FIRE, BASE_HP, BASE_ATTACK, List.of(new Empower(), new DoubleStrike(), new Counter()));
    }
}
