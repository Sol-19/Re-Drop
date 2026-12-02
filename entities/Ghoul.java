package entities;
import java.util.List;
import variants.ghoul.GhoulVariant;


public class Ghoul extends Monster {
    private static final int SLOT_COUNT = 3;

    Ghoul(GhoulVariant variant) {
        super(variant);
    }

    @Override
    public int getSlotCount() { return SLOT_COUNT; }

    @Override
    public List<String> getAllowedAbilities() {
        return List.of(
            "Regeneration", "Revive", "Weaken", "DoubleStrike",
            "Decay", "HealBlock", "Slow", "LowAccuracy"
        );
    }
}