package variants.ghoul;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class GraveGhoul extends GhoulVariant {
    public GraveGhoul() {
        super(Element.EARTH, 90, 8, List.of(new Revive(), new Weaken()));
    }
}
