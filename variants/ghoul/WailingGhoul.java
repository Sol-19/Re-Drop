package variants.ghoul;
import variants.Element;

public class WailingGhoul extends GhoulVariant {
    private static final int BASE_HP = 45;
    private static final int BASE_ATTACK = 15;

    public WailingGhoul() {
        super(Element.WIND, BASE_HP, BASE_ATTACK);
    }
}
