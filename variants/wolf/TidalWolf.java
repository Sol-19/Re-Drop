package variants.wolf;
import variants.Element;

public class TidalWolf extends WolfVariant {
    private static final int BASE_HP = 100;
    private static final int BASE_ATTACK = 12;

    public TidalWolf() {
        super(Element.WATER, BASE_HP, BASE_ATTACK);
    }
}
