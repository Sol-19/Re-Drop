package variants.slime;
import variants.Element;

public class BrineSlime extends SlimeVariant {
    private static final int BASE_HP = 50;
    private static final int BASE_ATTACK = 6;

    public BrineSlime() {
        super(Element.WATER, BASE_HP, BASE_ATTACK);
    }
}
