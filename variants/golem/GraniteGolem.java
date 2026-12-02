package variants.golem;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class GraniteGolem extends GolemVariant {
    private static final int BASE_HP = 150;
    private static final int BASE_ATTACK = 13;

    public GraniteGolem() {
        super(Element.EARTH, BASE_HP, BASE_ATTACK, List.of(new Guard(), new Reflect(), new Restore(), new Endure()));
    }
}
