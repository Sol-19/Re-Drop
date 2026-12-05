package variants.ghoul;
import variants.Element;

public class DrownedGhoul extends GhoulVariant {
    private static final int BASE_HP = 150;
    private static final int BASE_ATTACK = 14;

    public DrownedGhoul() {
        super(Element.WATER, BASE_HP, BASE_ATTACK);
    }
}
