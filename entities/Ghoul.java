package entities;
import variants.ghoul.GhoulVariant;


public class Ghoul extends Monster {
    // Slot count and allowed abilities come from Species.GHOUL.
    Ghoul(GhoulVariant variant) {
        super(variant);
    }
}