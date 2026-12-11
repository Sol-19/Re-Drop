package items.weapons;

import variants.Element;

public abstract class Weapon {
    /*
    Summary:
    Base class for the player's weapons. A weapon's power is added to the player's attack.
    The Dagger has no element, so check hasElement() before getElement().
     */
    private final int power;
    private final Element element; // null means no element

    protected Weapon(int power, Element element) {
        this.power = power;
        this.element = element;
    }

    public int getPower() { return power; }

    public Element getElement() { return element; }

    public boolean hasElement() { return element != null; }

    public String getName() { return getClass().getSimpleName(); }

    // "EarthHammer" -> "Earth Hammer"
    @Override
    public String toString() {
        return getName().replaceAll("(?<=[a-z])(?=[A-Z])", " ");
    }
}
