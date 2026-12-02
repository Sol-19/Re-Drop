package variants.golem;
import variants.Element;

public class StormGolem extends GolemVariant {
    private static final int BASE_HP = 75;
    private static final int BASE_ATTACK = 25;

    public StormGolem() {
        super(Element.WIND, BASE_HP, BASE_ATTACK);
    }
}
