package variants.wolf;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class GaleWolf extends WolfVariant {
    private static final int BASE_HP = 60;
    private static final int BASE_ATTACK = 20;

    public GaleWolf() {
        super(Element.WIND, BASE_HP, BASE_ATTACK, List.of(new Guard(), new DoubleStrike(), new Counter()));
    }
}
