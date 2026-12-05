package variants.wolf;
import variants.Element;

public class CinderWolf extends WolfVariant {
    private static final int BASE_HP = 160;
    private static final int BASE_ATTACK = 24;

    public CinderWolf() {
        super(Element.FIRE, BASE_HP, BASE_ATTACK);
    }
}
