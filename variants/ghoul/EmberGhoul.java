package variants.ghoul;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class EmberGhoul extends GhoulVariant {
    private static final int BASE_HP = 60;
    private static final int BASE_ATTACK = 12;

    public EmberGhoul() {
        super(Element.FIRE, BASE_HP, BASE_ATTACK, List.of(new DoubleStrike(), new Weaken()));
    }
}
