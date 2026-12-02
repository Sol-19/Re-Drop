package variants.golem;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class GraniteGolem extends GolemVariant {
    public GraniteGolem() {
        super(Element.EARTH, 150, 13, List.of(new Guard(), new Reflect(), new Restore(), new Endure()));
    }
}
