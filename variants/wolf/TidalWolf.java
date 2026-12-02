package variants.wolf;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class TidalWolf extends WolfVariant {
    public TidalWolf() {
        super(Element.WATER, 100, 12, List.of(new Empower(), new Guard(), new Counter()));
    }
}
