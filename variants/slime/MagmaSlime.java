package variants.slime;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class MagmaSlime extends SlimeVariant {
    public MagmaSlime() {
        super(Element.FIRE, 40, 8, List.of(new Reflect()));
    }
}
