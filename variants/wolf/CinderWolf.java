package variants.wolf;
import variants.Element;

public class CinderWolf extends WolfVariant {
    private static final int BASE_HP = 80;
    private static final int BASE_ATTACK = 16;

    public CinderWolf() {
        super(Element.FIRE, BASE_HP, BASE_ATTACK);
    }
}
