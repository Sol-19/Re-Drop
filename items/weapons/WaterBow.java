package items.weapons;

import variants.Element;

public class WaterBow extends Weapon {
    private static final int POWER = 5;

    public WaterBow() {
        super(POWER, Element.WATER);
    }
}
