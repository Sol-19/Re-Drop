package variants.ghoul;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class DrownedGhoul extends GhoulVariant {
    public DrownedGhoul() {
        super(Element.WATER, 75, 9, List.of(new Regeneration(), new Weaken()));
    }
}
