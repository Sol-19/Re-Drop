package variants.golem;
import variants.Element;

public class GraniteGolem extends GolemVariant {
    private static final int BASE_HP = 300;
    private static final int BASE_ATTACK = 20;

    public GraniteGolem() {
        super(Element.EARTH, BASE_HP, BASE_ATTACK);
    }
}
