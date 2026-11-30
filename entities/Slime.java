package entities;
import variants.slime.SlimeVariant;

public class Slime extends Monster {
    Slime(SlimeVariant variant) {
        super(variant);
    }

    @Override
    public int slotCount() { return 2; }
}