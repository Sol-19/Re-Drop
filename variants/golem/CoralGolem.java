package variants.golem;
import variants.Element;

public class CoralGolem extends GolemVariant {
    private static final int BASE_HP = 125;
    private static final int BASE_ATTACK = 15;

    public CoralGolem() {
        super(Element.WATER, BASE_HP, BASE_ATTACK);
    }
}
