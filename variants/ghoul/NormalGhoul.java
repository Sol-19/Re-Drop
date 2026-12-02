package variants.ghoul;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class NormalGhoul extends GhoulVariant {
    public NormalGhoul() {
        super(Element.NORMAL, 68, 11, List.of(new Regeneration(), new Weaken()));
    }
}
