package entities;
import java.util.List;
import variants.golem.GolemVariant;

public class Golem extends Monster {
    Golem(GolemVariant variant) {
        super(variant);
    }

    @Override
    public int slotCount() { return 5; }

    @Override
    public List<String> allowedAbilities() {
        return List.of(
            "Guard", "Reflect", "Restore", "Endure",
            "Vulnerable", "Recoil", "ReducedHealth", "Shutdown"
        );
    }
}