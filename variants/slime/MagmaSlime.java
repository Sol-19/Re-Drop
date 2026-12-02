package variants.slime;
import variants.Element;

public class MagmaSlime extends SlimeVariant {
    private static final int BASE_HP = 40;
    private static final int BASE_ATTACK = 8;

    public MagmaSlime() {
        super(Element.FIRE, BASE_HP, BASE_ATTACK);
    }
}
