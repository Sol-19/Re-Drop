package variants.golem;
import variants.Element;

public class GraniteGolem extends GolemVariant {
    private static final int BASE_HP = 150;
    private static final int BASE_ATTACK = 13;

    public GraniteGolem() {
        super(Element.EARTH, BASE_HP, BASE_ATTACK);
    }
}
