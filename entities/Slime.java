package entities;
import variants.slime.SlimeVariant;

public class Slime extends Monster {
    // Slot count and allowed abilities come from Species.SLIME.
    Slime(SlimeVariant variant) {
        super(variant);
    }
}