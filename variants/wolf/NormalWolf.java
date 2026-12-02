package variants.wolf;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class NormalWolf extends WolfVariant {
    public NormalWolf() {
        super(Element.NORMAL, 90, 15, List.of(new Empower(), new DoubleStrike(), new Counter()));
    }
}
