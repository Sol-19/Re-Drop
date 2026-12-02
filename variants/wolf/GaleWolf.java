package variants.wolf;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class GaleWolf extends WolfVariant {
    public GaleWolf() {
        super(Element.WIND, 60, 20, List.of(new Guard(), new DoubleStrike(), new Counter()));
    }
}
