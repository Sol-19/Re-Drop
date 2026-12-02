package entities;
import java.util.List;
import variants.golem.GolemVariant;

public class Golem extends Monster {
    private static final int SLOT_COUNT = 5;

    Golem(GolemVariant variant) {
        super(variant);
    }

    @Override
    public int getSlotCount() { return SLOT_COUNT; }

    @Override
    public List<String> getAllowedAbilities() {
        return List.of(
            "Guard", "Reflect", "Restore", "Endure",
            "Vulnerable", "Recoil", "ReducedHealth", "Shutdown"
        );
    }
}