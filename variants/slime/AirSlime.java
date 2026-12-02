package variants.slime;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class AirSlime extends SlimeVariant {
    private static final int BASE_HP = 30;
    private static final int BASE_ATTACK = 10;

    public AirSlime() {
        super(Element.WIND, BASE_HP, BASE_ATTACK, List.of(new Regeneration()));
    }
}
