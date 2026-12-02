package variants.golem;
import variants.Element;

public class NormalGolem extends GolemVariant {
    private static final int BASE_HP = 113;
    private static final int BASE_ATTACK = 18;

    public NormalGolem() {
        super(Element.NORMAL, BASE_HP, BASE_ATTACK);
    }
}
