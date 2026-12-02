package variants.slime;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class MudSlime extends SlimeVariant {
    private static final int BASE_HP = 60;
    private static final int BASE_ATTACK = 5;

    public MudSlime() {
        super(Element.EARTH, BASE_HP, BASE_ATTACK, List.of(new Guard()));
    }
}
