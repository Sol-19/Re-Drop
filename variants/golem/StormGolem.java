package variants.golem;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class StormGolem extends GolemVariant {
    private static final int BASE_HP = 75;
    private static final int BASE_ATTACK = 25;

    public StormGolem() {
        super(Element.WIND, BASE_HP, BASE_ATTACK, List.of(new Guard(), new Reflect(), new Restore(), new Endure()));
    }
}
