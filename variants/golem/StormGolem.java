package variants.golem;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class StormGolem extends GolemVariant {
    public StormGolem() {
        super(Element.WIND, 75, 25, List.of(new Guard(), new Reflect(), new Restore(), new Endure()));
    }
}
