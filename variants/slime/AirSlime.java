package variants.slime;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class AirSlime extends SlimeVariant {
    public AirSlime() {
        super(Element.WIND, 30, 10, List.of(new Regeneration()));
    }
}
