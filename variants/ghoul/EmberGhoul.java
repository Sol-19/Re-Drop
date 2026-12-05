package variants.ghoul;
import variants.Element;

public class EmberGhoul extends GhoulVariant {
    private static final int BASE_HP = 120;
    private static final int BASE_ATTACK = 18;

    public EmberGhoul() {
        super(Element.FIRE, BASE_HP, BASE_ATTACK);
    }
}
