package entities;
import java.util.List;
import variants.wolf.WolfVariant;

public class Wolf extends Monster {
    private static final int SLOT_COUNT = 4;

    Wolf(WolfVariant variant) {
        super(variant);
    }

    @Override
    public int getSlotCount() { return SLOT_COUNT; }

    @Override
    public List<String> getAllowedAbilities() {
        return List.of(
            "Empower", "Counter", "DoubleStrike", "Guard",
            "LowPower", "LowAccuracy", "Slow", "Vulnerable"
        );
    }
}