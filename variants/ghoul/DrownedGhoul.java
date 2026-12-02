package variants.ghoul;
import variants.Element;

public class DrownedGhoul extends GhoulVariant {
    private static final int BASE_HP = 75;
    private static final int BASE_ATTACK = 9;

    public DrownedGhoul() {
        super(Element.WATER, BASE_HP, BASE_ATTACK);
    }
}
