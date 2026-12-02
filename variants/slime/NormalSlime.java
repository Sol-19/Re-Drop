package variants.slime;
import variants.Element;

public class NormalSlime extends SlimeVariant {
    private static final int BASE_HP = 45;
    private static final int BASE_ATTACK = 7;

    public NormalSlime() {
        super(Element.NORMAL, BASE_HP, BASE_ATTACK);
    }
}
