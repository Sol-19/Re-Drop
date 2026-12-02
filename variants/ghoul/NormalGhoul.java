package variants.ghoul;
import variants.Element;

public class NormalGhoul extends GhoulVariant {
    private static final int BASE_HP = 68;
    private static final int BASE_ATTACK = 11;

    public NormalGhoul() {
        super(Element.NORMAL, BASE_HP, BASE_ATTACK);
    }
}
