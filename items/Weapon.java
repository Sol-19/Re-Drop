package items;
import variants.Element;

public enum Weapon {
    /*
    Summary:
    The player's weapons. A weapon's power is added to the player's attack.
    A weapon whose element is the monster's weakness deals double damage.

    The Dagger has no element (getElement() returns null), so check hasElement() first.
    toString() gives the display name ("Earth Hammer").
     */
    DAGGER(0, null),
    EARTH_HAMMER(5, Element.EARTH),
    WATER_BOW(5, Element.WATER),
    WIND_GAUNTLET(8, Element.WIND);

    private final int power;
    private final Element element; // null means no element

    Weapon(int power, Element element) {
        this.power = power;
        this.element = element;
    }

    public int getPower() { return power; }

    public Element getElement() { return element; }

    public boolean hasElement() { return element != null; }

    // EARTH_HAMMER -> "Earth Hammer"
    @Override
    public String toString() {
        StringBuilder text = new StringBuilder();
        for (String word : name().split("_")) {
            if (text.length() > 0) {
                text.append(' ');
            }
            text.append(word.charAt(0)).append(word.substring(1).toLowerCase());
        }
        return text.toString();
    }
}
