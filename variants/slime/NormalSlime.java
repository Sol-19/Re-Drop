package variants.slime;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class NormalSlime extends SlimeVariant {
    public NormalSlime() {
        super(Element.NORMAL, 45, 7, List.of(new DoubleStrike()));
    }
}
