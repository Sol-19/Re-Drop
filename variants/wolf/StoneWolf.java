package variants.wolf;
import variants.Element;

public class StoneWolf extends WolfVariant {
    private static final int BASE_HP = 240;
    private static final int BASE_ATTACK = 15;

    public StoneWolf() {
        super(Element.EARTH, BASE_HP, BASE_ATTACK);
    }
}
