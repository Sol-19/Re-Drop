package variants.ghoul;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class EmberGhoul extends GhoulVariant {
    public EmberGhoul() {
        super(Element.FIRE, 60, 12, List.of(new DoubleStrike(), new Weaken()));
    }
}
