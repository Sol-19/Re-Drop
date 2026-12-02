package entities;
import java.util.List;
import variants.slime.SlimeVariant;

public class Slime extends Monster {
    private static final int SLOT_COUNT = 2;

    Slime(SlimeVariant variant) {
        super(variant);
    }

    @Override
    public int getSlotCount() { return SLOT_COUNT; }

    @Override
    public List<String> getAllowedAbilities() {
        return List.of(
            "Regeneration", "DoubleStrike", "Guard", "Reflect",
            "Vulnerable", "Recoil", "LifeGift", "Decay"
        );
    }
}