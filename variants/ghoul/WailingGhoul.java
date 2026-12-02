package variants.ghoul;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class WailingGhoul extends GhoulVariant {
    private static final int BASE_HP = 45;
    private static final int BASE_ATTACK = 15;

    public WailingGhoul() {
        super(Element.WIND, BASE_HP, BASE_ATTACK, List.of(new Revive(), new DoubleStrike()));
    }
}
