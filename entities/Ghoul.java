package entities;
import java.util.List;
import variants.ghoul.GhoulVariant;


public class Ghoul extends Monster {
    Ghoul(GhoulVariant variant) {
        super(variant);
    }

    @Override
    public int slotCount() { return 3; }

    @Override
    public List<String> allowedAbilities() {
        return List.of(
            "Regeneration", "Revive", "Weaken", "DoubleStrike",
            "Decay", "HealBlock", "Slow", "LowAccuracy"
        );
    }
}