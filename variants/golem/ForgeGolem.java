package variants.golem;
import variants.Element;

public class ForgeGolem extends GolemVariant {
    private static final int BASE_HP = 100;
    private static final int BASE_ATTACK = 20;

    public ForgeGolem() {
        super(Element.FIRE, BASE_HP, BASE_ATTACK);
    }
}
