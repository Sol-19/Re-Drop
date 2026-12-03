package items.weapons;

import variants.Element;

public class WindGauntlet extends Weapon {
    private static final int POWER = 8;

    public WindGauntlet() {
        super(POWER, Element.WIND);
    }
}
