package entities;
import java.util.List;
import variants.golem.GolemVariant;

public class Golem extends Monster {
    private static final int SLOT_COUNT = 5;

    Golem(GolemVariant variant) {
        super(variant);
    }

    @Override
    public int slotCount() { return SLOT_COUNT; }

    @Override
    public List<String> allowedAbilities() {
        return List.of(
            "Guard", "Reflect", "Restore", "Endure",
            "Vulnerable", "Recoil", "ReducedHealth", "Shutdown"
        );
    }
}