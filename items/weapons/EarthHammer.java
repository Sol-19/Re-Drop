package items.weapons;

import variants.Element;

public class EarthHammer extends Weapon {
    private static final int POWER = 5;

    public EarthHammer() {
        super(POWER, Element.EARTH);
    }
}
