package variants.wolf;
import variants.Element;

public class GaleWolf extends WolfVariant {
    private static final int BASE_HP = 60;
    private static final int BASE_ATTACK = 20;

    public GaleWolf() {
        super(Element.WIND, BASE_HP, BASE_ATTACK);
    }
}
