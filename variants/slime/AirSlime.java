package variants.slime;
import variants.Element;

public class AirSlime extends SlimeVariant {
    private static final int BASE_HP = 60;
    private static final int BASE_ATTACK = 15;

    public AirSlime() {
        super(Element.WIND, BASE_HP, BASE_ATTACK);
    }
}
