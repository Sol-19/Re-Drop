package entities;
import java.util.List;
import variants.slime.SlimeVariant;

public class Slime extends Monster {
    Slime(SlimeVariant variant) {
        super(variant);
    }

    @Override
    public int slotCount() { return 2; }

    @Override
    public List<String> allowedAbilities() {
        return List.of(
            "Regeneration", "DoubleStrike", "Guard", "Reflect",
            "Vulnerable", "Recoil", "LifeGift", "Decay"
        );
    }
}