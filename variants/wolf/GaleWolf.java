package variants.wolf;
import variants.Element;

public class GaleWolf extends WolfVariant {
    private static final int BASE_HP = 120;
    private static final int BASE_ATTACK = 30;

    public GaleWolf() {
        super(Element.WIND, BASE_HP, BASE_ATTACK);
    }
}
