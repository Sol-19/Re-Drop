package variants.slime;
import variants.Element;

public class MudSlime extends SlimeVariant {
    private static final int BASE_HP = 120;
    private static final int BASE_ATTACK = 8;

    public MudSlime() {
        super(Element.EARTH, BASE_HP, BASE_ATTACK);
    }
}
