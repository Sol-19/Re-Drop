package entities;
import java.util.List;
import variants.wolf.WolfVariant;

public class Wolf extends Monster {
    Wolf(WolfVariant variant) {
        super(variant);
    }

    @Override
    public int slotCount() { return 4; }

    @Override
    public List<String> allowedAbilities() {
        return List.of(
            "Empower", "Counter", "DoubleStrike", "Guard",
            "LowPower", "LowAccuracy", "Slow", "Vulnerable"
        );
    }
}