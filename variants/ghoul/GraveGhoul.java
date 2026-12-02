package variants.ghoul;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class GraveGhoul extends GhoulVariant {
    private static final int BASE_HP = 90;
    private static final int BASE_ATTACK = 8;

    public GraveGhoul() {
        super(Element.EARTH, BASE_HP, BASE_ATTACK, List.of(new Revive(), new Weaken()));
    }
}
