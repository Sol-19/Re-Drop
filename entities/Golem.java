package entities;
import variants.golem.GolemVariant;

public class Golem extends Monster {
    Golem(GolemVariant variant) {
        super(variant);
    }

    @Override
    public int slotCount() { return 5; }
}