package variants.golem;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class ForgeGolem extends GolemVariant {
    public ForgeGolem() {
        super(Element.FIRE, 100, 20, List.of(new Guard(), new Reflect(), new Restore(), new Endure()));
    }
}
