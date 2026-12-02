package variants.wolf;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class CinderWolf extends WolfVariant {
    public CinderWolf() {
        super(Element.FIRE, 80, 16, List.of(new Empower(), new DoubleStrike(), new Counter()));
    }
}
