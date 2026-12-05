package variants.slime;
import variants.Element;

public class BrineSlime extends SlimeVariant {
    private static final int BASE_HP = 100;
    private static final int BASE_ATTACK = 9;

    public BrineSlime() {
        super(Element.WATER, BASE_HP, BASE_ATTACK);
    }
}
