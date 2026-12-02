package variants.ghoul;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class NormalGhoul extends GhoulVariant {
    private static final int BASE_HP = 68;
    private static final int BASE_ATTACK = 11;

    public NormalGhoul() {
        super(Element.NORMAL, BASE_HP, BASE_ATTACK, List.of(new Regeneration(), new Weaken()));
    }
}
