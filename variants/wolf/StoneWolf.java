package variants.wolf;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class StoneWolf extends WolfVariant {
    public StoneWolf() {
        super(Element.EARTH, 120, 10, List.of(new Empower(), new DoubleStrike(), new Guard()));
    }
}
