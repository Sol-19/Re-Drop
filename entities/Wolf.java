package entities;
import java.util.List;
import variants.wolf.WolfVariant;

public class Wolf extends Monster {
    private static final int SLOT_COUNT = 4;

    Wolf(WolfVariant variant) {
        super(variant);
    }

    @Override
    public int slotCount() { return SLOT_COUNT; }

    @Override
    public List<String> allowedAbilities() {
        return List.of(
            "Empower", "Counter", "DoubleStrike", "Guard",
            "LowPower", "LowAccuracy", "Slow", "Vulnerable"
        );
    }
}