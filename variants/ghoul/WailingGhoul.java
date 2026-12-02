package variants.ghoul;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class WailingGhoul extends GhoulVariant {
    public WailingGhoul() {
        super(Element.WIND, 45, 15, List.of(new Revive(), new DoubleStrike()));
    }
}
