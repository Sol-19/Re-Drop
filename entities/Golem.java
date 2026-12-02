package entities;
import variants.golem.GolemVariant;

public class Golem extends Monster {
    // Slot count and allowed abilities come from Species.GOLEM.
    Golem(GolemVariant variant) {
        super(variant);
    }
}