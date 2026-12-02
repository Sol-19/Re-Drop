package entities;
import variants.wolf.WolfVariant;

public class Wolf extends Monster {
    // Slot count and allowed abilities come from Species.WOLF.
    Wolf(WolfVariant variant) {
        super(variant);
    }
}