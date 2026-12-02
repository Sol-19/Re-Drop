package variants.golem;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class NormalGolem extends GolemVariant {
    public NormalGolem() {
        super(Element.NORMAL, 113, 18, List.of(new Guard(), new Reflect(), new Restore(), new Endure()));
    }
}
