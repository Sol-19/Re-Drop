package variants.ghoul;
import variants.Element;

public class GraveGhoul extends GhoulVariant {
    private static final int BASE_HP = 90;
    private static final int BASE_ATTACK = 8;

    public GraveGhoul() {
        super(Element.EARTH, BASE_HP, BASE_ATTACK);
    }
}
