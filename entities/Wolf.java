package entities;
import variants.wolf.WolfVariant;

public class Wolf extends Monster {
    Wolf(WolfVariant variant) {
        super(variant);
    }

    @Override
    public int slotCount() { return 4; }
}