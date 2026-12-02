package variants.slime;
import variants.Element;
import abilities.buffs.*;
import java.util.List;

public class MudSlime extends SlimeVariant {
    public MudSlime() {
        super(Element.EARTH, 60, 5, List.of(new Guard()));
    }
}
