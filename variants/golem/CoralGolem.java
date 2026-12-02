package variants.golem;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class CoralGolem extends GolemVariant {
    public CoralGolem() {
        super(Element.WATER, 125, 15, List.of(new Guard(), new Reflect(), new Restore(), new Endure()));
    }
}
