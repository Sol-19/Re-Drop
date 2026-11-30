package entities;
import variants.ghoul.GhoulVariant;

public class Ghoul extends Monster {
    Ghoul(GhoulVariant variant) {
        super(variant);
    }

    @Override
    public int slotCount() { return 3; }
}