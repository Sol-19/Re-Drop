package variants.ghoul;
import variants.Element;

public class GraveGhoul extends GhoulVariant {
    private static final int BASE_HP = 180;
    private static final int BASE_ATTACK = 12;

    public GraveGhoul() {
        super(Element.EARTH, BASE_HP, BASE_ATTACK);
    }
}
