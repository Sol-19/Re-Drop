package variants.slime;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class BrineSlime extends SlimeVariant {
    public BrineSlime() {
        super(Element.WATER, 50, 6, List.of(new DoubleStrike()));
    }
}
