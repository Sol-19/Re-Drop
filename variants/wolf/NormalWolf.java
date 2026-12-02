package variants.wolf;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class NormalWolf extends WolfVariant {
    private static final int BASE_HP = 90;
    private static final int BASE_ATTACK = 15;

    public NormalWolf() {
        super(Element.NORMAL, BASE_HP, BASE_ATTACK, List.of(new Empower(), new DoubleStrike(), new Counter()));
    }
}
